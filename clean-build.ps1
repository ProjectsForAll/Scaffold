# Removes this project's Gradle output dirs when files are locked by daemons or OneDrive.
# Usage: .\clean-build.ps1

$ErrorActionPreference = 'Continue'

$ProjectRoot = $PSScriptRoot
$Gradlew = Join-Path $ProjectRoot 'gradlew.bat'
$DeleteRetries = 4
$RetryDelaySeconds = 2

Set-Location $ProjectRoot

function Stop-GradleDaemons {
    if (-not (Test-Path $Gradlew)) {
        Write-Warning 'gradlew.bat not found; skipping daemon stop.'
        return
    }

    Write-Host 'Stopping Gradle daemons...'
    & $Gradlew --stop 2>&1 | ForEach-Object { Write-Host $_ }
    Start-Sleep -Seconds $RetryDelaySeconds
}

function Clear-LockAttributes {
    param([string]$Path)

    if (-not (Test-Path $Path)) {
        return
    }

    attrib -R -S -H "$Path\*" /S /D 2>$null
    Get-ChildItem -Path $Path -Recurse -Force -ErrorAction SilentlyContinue | ForEach-Object {
        try {
            $_.Attributes = [IO.FileAttributes]::Normal
        } catch {
        }
    }
}

function Remove-DirectoryForce {
    param([string]$Path)

    if (-not (Test-Path $Path)) {
        return $true
    }

    Clear-LockAttributes -Path $Path

    cmd /c "rd /s /q `"$Path`"" 2>$null
    if (-not (Test-Path $Path)) {
        return $true
    }

    try {
        Remove-Item -LiteralPath $Path -Recurse -Force -ErrorAction Stop
        return $true
    } catch {
        return $false
    }
}

function Remove-WithRobocopyMirror {
    param([string]$Path)

    $emptyDir = Join-Path $env:TEMP ("scaffold-empty-{0}" -f [guid]::NewGuid().ToString('N'))
    New-Item -ItemType Directory -Path $emptyDir -Force | Out-Null

    try {
        & robocopy $emptyDir $Path /MIR /R:3 /W:2 /NFL /NDL /NJH /NJS | Out-Null
        return ($LASTEXITCODE -le 7)
    } finally {
        Remove-Item -LiteralPath $emptyDir -Recurse -Force -ErrorAction SilentlyContinue
    }
}

function Move-LockedDirectoryAside {
    param([string]$Path)

    $parent = Split-Path -Parent $Path
    $name = Split-Path -Leaf $Path
    $stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
    $aside = Join-Path $parent ("{0}.trash-{1}" -f $name, $stamp)

    try {
        Rename-Item -LiteralPath $Path -NewName (Split-Path -Leaf $aside) -ErrorAction Stop
    } catch {
        return $false
    }

    Write-Host "Renamed locked folder to $aside"
    Write-Host 'Gradle can use a fresh output dir. The trash folder will be removed when the lock drops.'

    Start-Job -ScriptBlock {
        param($Target)
        Start-Sleep -Seconds 5
        for ($i = 0; $i -lt 12; $i++) {
            if (-not (Test-Path -LiteralPath $Target)) {
                break
            }
            cmd /c "rd /s /q `"$Target`"" 2>$null
            if (-not (Test-Path -LiteralPath $Target)) {
                break
            }
            Start-Sleep -Seconds 5
        }
    } -ArgumentList $aside | Out-Null

    return $true
}

function Remove-BuildDirectory {
    param([string]$Path)

    if (-not (Test-Path $Path)) {
        Write-Host "Skip (missing): $Path"
        return $true
    }

    Write-Host "Removing $Path ..."

    for ($attempt = 1; $attempt -le $DeleteRetries; $attempt++) {
        if (Remove-DirectoryForce -Path $Path) {
            Write-Host "Removed $Path"
            return $true
        }

        if ($attempt -lt $DeleteRetries) {
            Write-Host "  Delete attempt $attempt failed; stopping daemons and retrying in ${RetryDelaySeconds}s..."
            Stop-GradleDaemons
        }
    }

    Write-Host "Direct delete failed for $Path; trying robocopy mirror trick..."
    Remove-WithRobocopyMirror -Path $Path | Out-Null
    Clear-LockAttributes -Path $Path

    if (Remove-DirectoryForce -Path $Path) {
        Write-Host "Removed $Path"
        return $true
    }

    Write-Host "Delete still blocked (OneDrive or another process). Moving the folder aside..."
    if (Move-LockedDirectoryAside -Path $Path) {
        return $true
    }

    Write-Host "FAILED: Could not delete or rename $Path" -ForegroundColor Red
    return $false
}

Stop-GradleDaemons

Get-ChildItem -LiteralPath $ProjectRoot -Force -Directory -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -match '^(build|target)\.trash-' } |
    ForEach-Object {
        Write-Host "Removing leftover $($_.FullName) ..."
        Remove-DirectoryForce -Path $_.FullName | Out-Null
    }

# Default Gradle output is build/. shadowJar is not redirected to target/.
$BuildDirs = @(
    (Join-Path $ProjectRoot 'build'),
    (Join-Path $ProjectRoot 'target')
)

$failed = @()
foreach ($dir in $BuildDirs) {
    if (-not (Remove-BuildDirectory -Path $dir)) {
        $failed += $dir
    }
}

if ($failed.Count -gt 0) {
    Write-Host ''
    Write-Host 'Some build directories could not be deleted:' -ForegroundColor Red
    $failed | ForEach-Object { Write-Host "  $_" }
    Write-Host ''
    Write-Host 'Close any terminal or IDE using those folders,'
    Write-Host 'reload the Cursor/IDE window to stop the Gradle language server,'
    Write-Host 'then run this script again.'
    exit 1
}

Write-Host ''
Write-Host 'Successfully removed build directories.'
exit 0
