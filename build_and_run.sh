#!/bin/bash
# SkillSwap - Build and Run Script
# Run this from your SYSTEM TERMINAL (not VS Code's Flatpak terminal)

cd "$(dirname "$0")"
PROJECT_DIR=$(pwd)
SRC_DIR="$PROJECT_DIR/src"
OUT_DIR="$PROJECT_DIR/out"
LIB_DIR="$PROJECT_DIR/lib"
JDBC_JAR="$LIB_DIR/postgresql-42.7.3.jar"

echo "╔══════════════════════════════════════╗"
echo "║    ⏰ SkillSwap Build & Run          ║"
echo "╚══════════════════════════════════════╝"

# Check prerequisites
echo ""
echo "🔍 Checking prerequisites..."
java -version 2>&1 | head -1 || { echo "❌ Java not found!"; exit 1; }
javac -version 2>&1 || { echo "❌ javac not found!"; exit 1; }

if [ ! -f "$JDBC_JAR" ]; then
    echo "❌ PostgreSQL JDBC driver not found at $JDBC_JAR"
    exit 1
fi
echo "✅ JDBC driver found"

# Clean & create output directory
echo ""
echo "🔨 Compiling..."
rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

# Copy config.properties to output directory
cp "$PROJECT_DIR/config.properties" "$OUT_DIR/"

# Find all Java source files
find "$SRC_DIR" -name "*.java" > /tmp/skillswap_sources.txt
TOTAL=$(wc -l < /tmp/skillswap_sources.txt)
echo "   Found $TOTAL Java source files"

# Compile
javac -cp "$JDBC_JAR" -d "$OUT_DIR" -sourcepath "$SRC_DIR" @/tmp/skillswap_sources.txt 2>&1

if [ $? -ne 0 ]; then
    echo ""
    echo "❌ Compilation failed! Check errors above."
    exit 1
fi

echo "✅ Compilation successful!"

# Run
echo ""
echo "🚀 Starting SkillSwap..."
echo "════════════════════════════════════════"
cd "$OUT_DIR"
java -cp ".:$JDBC_JAR" com.skillswap.exchange.main.SkillSwapApp
