#!/bin/bash

APP_DIR=$(cd "$(dirname "$0")"; pwd)

echo "======================================"
echo "    物料管理系统 - 更新脚本"
echo "======================================"
echo ""

echo "🔄 正在更新系统..."
echo ""

# 检查并停止正在运行的后端服务
echo "🔍 检查是否有正在运行的后端服务..."
PID=$(lsof -ti:8080 2>/dev/null)
if [ ! -z "$PID" ]; then
    echo "⚠️  检测到后端服务正在运行 (PID: $PID)"
    echo "🛑 正在停止服务..."
    kill $PID
    sleep 2
    # 确认进程已停止
    if lsof -ti:8080 >/dev/null 2>&1; then
        echo "⚠️  服务未能正常停止，尝试强制停止..."
        kill -9 $PID
        sleep 1
    fi
    echo "✅ 服务已停止"
else
    echo "✅ 没有检测到运行中的服务"
fi
echo ""

echo "📦 步骤1: 构建前端代码..."
cd "$APP_DIR/frontend"
npm run build
if [ $? -eq 0 ]; then
    echo "✅ 前端构建成功"
else
    echo "❌ 前端构建失败"
    exit 1
fi

echo ""
echo "📦 步骤2: 复制前端资源..."
cp -r dist/* "$APP_DIR/backend/src/main/resources/static/"
echo "✅ 前端资源复制完成"

echo ""
echo "📦 步骤3: 构建后端代码..."
cd "$APP_DIR/backend"
mvn clean package -DskipTests
if [ $? -eq 0 ]; then
    echo "✅ 后端构建成功"
else
    echo "❌ 后端构建失败"
    exit 1
fi

echo ""
echo "📦 步骤4: 更新独立应用..."
cp target/material-system-0.0.1-SNAPSHOT.jar "$APP_DIR/MaterialSystem.app/Contents/Resources/"
echo "✅ 独立应用更新完成"

echo ""
echo "======================================"
echo "✅ 系统更新完成！"
echo ""
echo "🚀 运行方式:"
echo "  1. 双击 MaterialSystem.app"
echo "  2. 或运行 ./启动物料管理系统.command"
echo "  3. 访问 http://localhost:8080"
echo "======================================"

read -p "按任意键退出..."
