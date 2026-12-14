@echo off
echo ================================
echo 前端开发服务器启动脚本
echo ================================
echo.

echo [1/2] 检查依赖...
if not exist "node_modules" (
    echo 正在安装依赖...
    call npm install
    if %ERRORLEVEL% NEQ 0 (
        echo 依赖安装失败
        pause
        exit /b 1
    )
)

echo.
echo [2/2] 启动开发服务器...
echo 前端服务地址: http://localhost:3000
echo 按 Ctrl+C 停止服务
echo.
call npm run dev

pause

