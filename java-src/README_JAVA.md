# Java 版

## 运行要求
- JDK 11+

## 多系统运行指南

### Windows
```powershell
# 进入目录
cd java-src
# 编译
javac -encoding UTF-8 Game.java
# 运行
java -Dfile.encoding=UTF-8 Game
```

### macOS/Linux
```bash
cd java-src
javac Game.java
java Game
```

## 打包为JAR
```bash
# 创建manifest文件
echo "Main-Class: Game" > manifest.txt
# 编译打包
jar cfm game.jar manifest.txt *.class
# 运行打包版
java -jar game.jar
```

## 控制方式
- 方向键：移动
- Q：退出游戏
- C：重新开始

[返回主文档](../README.md)