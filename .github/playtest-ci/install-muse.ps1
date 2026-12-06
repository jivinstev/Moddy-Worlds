# The isle-real-wish leg (MMVU playtest-ci, on Windows): Muse Code installed the way a player installs it (its own
# installer), so the watch offers "Use API keys" (MUSE_API_KEY is given only to the playtest step). No sign-in: the key
# is the way of paying here.
$ErrorActionPreference = 'Stop'
$env:MUSE_LOGIN = '0'               # never start a device sign-in on a runner
$env:MUSE_NO_MODIFY_PATH = '1'
Invoke-RestMethod https://dev.meta.ai/install.ps1 | Invoke-Expression
$dir = Join-Path $env:LOCALAPPDATA 'Programs\muse'
Get-ChildItem -Force $dir | Format-Table Name, Length
