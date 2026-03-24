@echo off
title Matte - Startup
echo ============================================
echo   Matte - Starting Services
echo ============================================
echo.

:: Check if Ollama is already running
tasklist /FI "IMAGENAME eq ollama.exe" 2>NUL | find /I "ollama.exe" >NUL
if %ERRORLEVEL%==0 (
    echo [OK] Ollama is already running
) else (
    echo [..] Starting Ollama with OLLAMA_ORIGINS=* ...
    start "Ollama" cmd /k "set OLLAMA_ORIGINS=* && set OLLAMA_HOST=0.0.0.0 && ollama serve"
    timeout /t 5 /nobreak >NUL
    echo [OK] Ollama started
)

echo.

:: Start Cloudflare tunnel for Ollama
echo [..] Starting Cloudflare tunnel for Ollama (port 11434)...
start "Matte - Ollama Tunnel" cmd /k "cloudflared tunnel --url http://localhost:11434"
timeout /t 8 /nobreak >NUL
echo [OK] Cloudflare tunnel started (check the window for your URL)

echo.
echo ============================================
echo   All services running!
echo ============================================
echo.
echo   Ollama:      http://localhost:11434
echo   Ollama URL:  Check the "Matte - Ollama Tunnel" window
echo                for your trycloudflare.com URL
echo.
echo   Paste the Cloudflare URL into Matte app settings.
echo.
echo   Close this window anytime - services run independently.
echo ============================================
pause
