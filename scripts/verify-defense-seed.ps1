[CmdletBinding()]
param(
    [string]$BaseUrl = 'http://127.0.0.1:8088'
)

$ErrorActionPreference = 'Stop'
if ([string]::IsNullOrWhiteSpace($env:DEMO_PASSWORD)) {
    throw '请仅在当前会话设置 DEMO_PASSWORD；脚本不会显示或保存密码。'
}

function Get-Csrf([Microsoft.PowerShell.Commands.WebRequestSession]$Session) {
    Invoke-RestMethod -Uri "$BaseUrl/api/v1/auth/csrf" -WebSession $Session | Out-Null
    $cookie = $Session.Cookies.GetCookies([Uri]$BaseUrl)['XSRF-TOKEN']
    if ($null -eq $cookie) { throw '未收到 XSRF-TOKEN Cookie。' }
    return [Uri]::UnescapeDataString($cookie.Value)
}

function Login([string]$Username) {
    $session = [Microsoft.PowerShell.Commands.WebRequestSession]::new()
    $token = Get-Csrf $session
    $body = @{ username = $Username; password = $env:DEMO_PASSWORD } | ConvertTo-Json
    $me = Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/v1/auth/login" -WebSession $session `
        -Headers @{ 'X-XSRF-TOKEN' = $token } -ContentType 'application/json; charset=utf-8' -Body $body
    return @{ session = $session; me = $me }
}

$health = Invoke-RestMethod -Uri "$BaseUrl/actuator/health"
if ($health.status -ne 'UP') { throw "健康检查不是 UP：$($health.status)" }

$questions = Invoke-RestMethod -Uri "$BaseUrl/api/v1/questions?page=1&size=100"
$tags = Invoke-RestMethod -Uri "$BaseUrl/api/v1/tags/popular?limit=100"
if ($questions.total -lt 20) { throw "种子问题不足 20，实际为 $($questions.total)。" }
if (@($tags).Count -lt 5) { throw "种子标签不足 5，实际为 $(@($tags).Count)。" }

$studentA = Login '2023001'
$studentB = Login '2023002'
$admin = Login 'admin01'
if ($studentA.me.role -ne 'STUDENT' -or $studentB.me.role -ne 'STUDENT' -or $admin.me.role -ne 'ADMIN') {
    throw '三个演示账号的角色不符合预期。'
}

[pscustomobject]@{
    status = 'PASS'
    health = $health.status
    questionCount = $questions.total
    tagCount = @($tags).Count
    accounts = @('2023001:STUDENT', '2023002:STUDENT', 'admin01:ADMIN')
} | ConvertTo-Json -Depth 4
