param(
    [int]$Port = 18081,
    [string]$Project = 'ml-registry-validation'
)
$ErrorActionPreference = 'Stop'

function Invoke-Compose {
    & docker compose -p $Project @args
    if ($LASTEXITCODE -ne 0) { throw "Docker Compose a échoué ($LASTEXITCODE)." }
}

function Test-Route($Method, $Path, $Expected, $Body) {
    $request = @{
        Uri = "http://127.0.0.1:$Port$Path"
        Method = $Method
        SkipHttpErrorCheck = $true
        TimeoutSec = 15
    }
    if ($null -ne $Body) {
        $request.Body = ConvertTo-Json -InputObject $Body -Depth 6 -Compress
        $request.ContentType = 'application/json'
    }
    $response = Invoke-WebRequest @request
    Write-Host "$Method $Path -> $($response.StatusCode)"
    if ($response.StatusCode -ne $Expected) { throw $response.Content }
    if ($response.Content) { return ConvertFrom-Json $response.Content }
}

if (!$env:DB_PASSWORD -or !$env:MYSQL_ROOT_PASSWORD) {
    throw 'Chargez DB_PASSWORD et MYSQL_ROOT_PASSWORD pour le projet Compose de test.'
}
$env:API_PORT = "$Port"
Invoke-Compose up -d --wait --wait-timeout 180
Invoke-Compose ps
$welcome = Test-Route GET / 200
if ($welcome.status -ne 'OK') { throw 'Statut inattendu sur GET /.' }
Write-Host "Message de bienvenue : $($welcome.message)"

$suffix = [guid]::NewGuid().ToString('N').Substring(0, 8)
$user = Test-Route POST /users 201 @{
    firstName = 'Phase'; lastName = 'Validation'; email = "compose-$suffix@example.test"
}
$model = Test-Route POST /models 201 @{
    name = "Model $suffix"; description = 'Modele de validation'; framework = 'pytorch'
    version = '1.0.0'; artifactUrl = 'https://example.test/model'; tags = @("test-$suffix"); owner = $user.id
}
$evaluation = Test-Route POST /evaluations 201 @{
    metric = 'accuracy'; value = 0.85; datasetName = 'Test dataset'; author = $user.id; model = $model.id
}
if (!$user.id -or !$model.id -or !$evaluation.id) { throw 'Identifiants manquants.' }

foreach ($path in @('/users', "/users/$($user.id)", '/models', "/models/$($model.id)",
    "/users/$($user.id)/models", "/tags/test-$suffix/models", '/tags', '/evaluations',
    "/models/$($model.id)/evaluations", "/users/$($user.id)/evaluations")) {
    $response = Test-Route GET $path 200
    if ($path -eq '/tags' -and "test-$suffix" -notin $response.data) { throw 'Tag absent.' }
}
$updatedUser = Test-Route PATCH "/users/$($user.id)" 200 @{ firstName = 'Testeur' }
$updatedModel = Test-Route PATCH "/models/$($model.id)" 200 @{ version = '1.0.1' }
if ($updatedUser.firstName -ne 'Testeur' -or $updatedModel.version -ne '1.0.1') {
    throw 'Mise à jour non confirmée.'
}
Test-Route POST /users 400 @{} | Out-Null
Test-Route GET /route-inexistante-phase2 404 | Out-Null

Invoke-Compose up -d --force-recreate --wait --wait-timeout 180
$persistedModel = Test-Route GET "/models/$($model.id)" 200
$persistedEvaluations = Test-Route GET "/models/$($model.id)/evaluations" 200
if ($persistedModel.version -ne '1.0.1' -or $evaluation.id -notin $persistedEvaluations.data.id) {
    throw 'Persistance non confirmée après recréation des conteneurs.'
}
Write-Host 'Persistance MySQL confirmée après recréation des deux conteneurs.'
Test-Route DELETE "/evaluations/$($evaluation.id)" 200 | Out-Null
Test-Route DELETE "/models/$($model.id)" 200 | Out-Null
Test-Route DELETE "/users/$($user.id)" 200 | Out-Null
Test-Route GET "/models/$($model.id)" 404 | Out-Null
