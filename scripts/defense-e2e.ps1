[CmdletBinding()]
param(
    [string]$BaseUrl = 'http://127.0.0.1:8088',
    [int]$ProjectionTimeoutSeconds = 30,
    [string]$EvidencePath = ''
)

$ErrorActionPreference = 'Stop'
if ([string]::IsNullOrWhiteSpace($env:CO_E2E_PASSWORD)) {
    throw '请仅在当前会话设置 CO_E2E_PASSWORD；脚本不会显示或保存密码。'
}
if ([string]::IsNullOrWhiteSpace($env:DEMO_PASSWORD)) {
    throw '请仅在当前会话设置 DEMO_PASSWORD，用于管理员登录；脚本不会显示或保存密码。'
}

$runId = Get-Date -Format 'MMddHHmmss'
$results = [System.Collections.Generic.List[object]]::new()

function Add-Result([string]$Step, [string]$Result, [string]$Detail) {
    $results.Add([pscustomobject]@{ step = $Step; result = $Result; detail = $Detail })
    Write-Host "[$Result] $Step - $Detail"
}

function Get-Csrf([Microsoft.PowerShell.Commands.WebRequestSession]$Session) {
    Invoke-RestMethod -Uri "$BaseUrl/api/v1/auth/csrf" -WebSession $Session | Out-Null
    $cookie = $Session.Cookies.GetCookies([Uri]$BaseUrl)['XSRF-TOKEN']
    if ($null -eq $cookie) { throw '未收到 XSRF-TOKEN Cookie。' }
    return [Uri]::UnescapeDataString($cookie.Value)
}

function Invoke-Co(
    [Microsoft.PowerShell.Commands.WebRequestSession]$Session,
    [string]$Method,
    [string]$Path,
    [object]$Body = $null
) {
    $args = @{
        Method = $Method
        Uri = "$BaseUrl/api$Path"
        WebSession = $Session
    }
    if ($Method -ne 'GET') { $args.Headers = @{ 'X-XSRF-TOKEN' = (Get-Csrf $Session) } }
    if ($null -ne $Body) {
        $args.ContentType = 'application/json; charset=utf-8'
        $args.Body = $Body | ConvertTo-Json -Depth 8
    }
    return Invoke-RestMethod @args
}

function Register([string]$Username, [string]$DisplayName, [string]$Email) {
    $session = [Microsoft.PowerShell.Commands.WebRequestSession]::new()
    $payload = @{
        username = $Username
        password = $env:CO_E2E_PASSWORD
        displayName = $DisplayName
        email = $Email
        college = '计算机工程学院'
        className = '答辩验收班'
    }
    $registered = Invoke-Co $session 'POST' '/v1/auth/register' $payload
    Invoke-Co $session 'POST' '/v1/auth/login' @{ username = $Username; password = $env:CO_E2E_PASSWORD } | Out-Null
    return @{ id = [long]$registered.id; session = $session }
}

function Login-Admin() {
    $session = [Microsoft.PowerShell.Commands.WebRequestSession]::new()
    $me = Invoke-Co $session 'POST' '/v1/auth/login' @{ username = 'admin01'; password = $env:DEMO_PASSWORD }
    if ($me.role -ne 'ADMIN') { throw 'admin01 不是 ADMIN。' }
    return $session
}

function Expect-Status([scriptblock]$Action, [int]$ExpectedStatus, [string]$Step) {
    try {
        & $Action | Out-Null
        throw "$Step 应返回 HTTP $ExpectedStatus，实际成功。"
    } catch {
        $response = $_.Exception.Response
        if ($null -eq $response -or [int]$response.StatusCode -ne $ExpectedStatus) { throw }
        Add-Result $Step 'PASS' "服务端返回 HTTP $ExpectedStatus"
    }
}

function Wait-For([string]$Step, [scriptblock]$Condition) {
    $deadline = (Get-Date).AddSeconds($ProjectionTimeoutSeconds)
    do {
        try {
            $detail = & $Condition
            if ($null -ne $detail) {
                Add-Result $Step 'PASS' ([string]$detail)
                return
            }
        } catch {
            $lastError = $_.Exception.Message
        }
        Start-Sleep -Milliseconds 500
    } while ((Get-Date) -lt $deadline)
    throw "$Step 在 $ProjectionTimeoutSeconds 秒内未满足。$lastError"
}

try {
    $health = Invoke-RestMethod -Uri "$BaseUrl/actuator/health"
    if ($health.status -ne 'UP') { throw "健康检查不是 UP：$($health.status)" }
    Add-Result '应用健康检查' 'PASS' 'UP'

    $usernameA = "e2eA$runId"
    $usernameB = "e2eB$runId"
    $a = Register $usernameA "验收甲$runId" "a-$runId@example.test"
    $b = Register $usernameB "验收乙$runId" "b-$runId@example.test"
    $admin = Login-Admin
    Add-Result '注册与三角色登录' 'PASS' '学生 A、学生 B 注册登录，管理员登录；密码未记录'

    $title = "【E2E测试数据】中文幂等验收 $runId"
    $question = Invoke-Co $a.session 'POST' '/v1/questions' @{
        title = $title
        body = "验证 Markdown 代码块与 HTML 安全处理。``n``````java``nSystem.out.println(`"safe`" );``n````````n<script>alert('blocked')</script>"
        tags = @('答辩验收', '中文搜索', '安全')
    }
    $questionId = [long]$question.id
    Add-Result '带标签发布问题' 'PASS' "questionId=$questionId"

    $answer1 = Invoke-Co $b.session 'POST' "/v1/questions/$questionId/answers" @{
        body = '第一条回答用于投票和采纳，验证事件、声誉与通知完整链路。'
    }
    $answer2 = Invoke-Co $b.session 'POST' "/v1/questions/$questionId/answers" @{
        body = '【E2E测试数据】第二条回答专用于管理员软下架验证。'
    }
    Add-Result '学生 B 回答' 'PASS' "answerIds=$($answer1.id),$($answer2.id)"

    Invoke-Co $a.session 'PUT' '/v1/votes' @{ targetType = 'ANSWER'; targetId = [long]$answer1.id; value = 1 } | Out-Null
    Invoke-Co $a.session 'PUT' "/v1/questions/$questionId/accepted-answer" @{ answerId = [long]$answer1.id } | Out-Null
    Add-Result '投赞成票并采纳' 'PASS' "acceptedAnswerId=$($answer1.id)"

    Expect-Status { Invoke-Co $b.session 'PUT' "/v1/questions/$questionId" @{
        title = '越权篡改标题不应成功'; body = '越权编辑请求必须由服务端拒绝，不能只隐藏网页按钮。'; tags = @('安全')
    } } 403 '学生 B 越权编辑学生 A 问题'

    Wait-For '中文搜索投影' {
        $search = Invoke-Co $b.session 'GET' "/v1/search/questions?q=$([Uri]::EscapeDataString('中文幂等验收'))&page=1"
        if (@($search.items | Where-Object id -eq $questionId).Count -eq 1) { return "命中 questionId=$questionId" }
        return $null
    }

    Wait-For '声誉结算' {
        $profile = Invoke-Co $b.session 'GET' "/v1/users/$($b.id)/reputation"
        if ([int]$profile.reputation -ge 15) { return "studentB reputation=$($profile.reputation)" }
        return $null
    }

    Wait-For '通知投影' {
        $notifications = Invoke-Co $b.session 'GET' '/v1/notifications?page=1&size=100'
        $accepted = @($notifications.items | Where-Object type -eq 'ANSWER_ACCEPTED' | Select-Object -First 1)
        if ($accepted.Count -eq 1) {
            Invoke-Co $b.session 'POST' "/v1/notifications/$($accepted[0].id)/read" | Out-Null
            return "ANSWER_ACCEPTED notificationId=$($accepted[0].id)，已标为已读"
        }
        return $null
    }

    Invoke-Co $admin 'DELETE' "/v1/answers/$($answer2.id)" | Out-Null
    $detail = Invoke-Co $a.session 'GET' "/v1/questions/$questionId"
    if (@($detail.answers | Where-Object id -eq ([long]$answer2.id)).Count -ne 0) { throw '被下架回答仍对学生可见。' }
    if ([long]$detail.acceptedAnswerId -ne [long]$answer1.id) { throw '保留的第一条回答不再是已采纳答案。' }
    if ($detail.bodyHtml -match '<script') { throw '正文 HTML 中仍包含 script 标签。' }
    Add-Result '管理员下架回答与 HTML 安全' 'PASS' '第二条回答不可见；第一条已采纳回答保留；script 未渲染'

    $board = Invoke-Co $a.session 'GET' '/v1/leaderboard?period=all&limit=100'
    if (@($board | Where-Object userId -eq $b.id).Count -ne 1) { throw '学生 B 未出现在排行榜。' }
    Add-Result '排行榜' 'PASS' '学生 B 已出现'

    $summary = [pscustomobject]@{
        runId = $runId
        timestamp = (Get-Date).ToString('o')
        baseUrl = $BaseUrl
        status = 'PASS'
        questionId = $questionId
        acceptedAnswerId = [long]$answer1.id
        removedAnswerId = [long]$answer2.id
        results = $results
        note = '测试账号与问题位于隔离验收数据库；未记录任何密码。'
    }
    if ($EvidencePath) {
        $parent = Split-Path -Parent $EvidencePath
        if ($parent) { New-Item -ItemType Directory -Force -Path $parent | Out-Null }
        $summary | ConvertTo-Json -Depth 8 | Set-Content -LiteralPath $EvidencePath -Encoding utf8
    }
    $summary | ConvertTo-Json -Depth 8
} catch {
    Add-Result 'E2E 执行' 'FAIL' $_.Exception.Message
    $failure = [pscustomobject]@{
        runId = $runId
        timestamp = (Get-Date).ToString('o')
        baseUrl = $BaseUrl
        status = 'FAIL'
        error = $_.Exception.Message
        results = $results
    }
    if ($EvidencePath) {
        $parent = Split-Path -Parent $EvidencePath
        if ($parent) { New-Item -ItemType Directory -Force -Path $parent | Out-Null }
        $failure | ConvertTo-Json -Depth 8 | Set-Content -LiteralPath $EvidencePath -Encoding utf8
    }
    throw
}
