# Python 版

## 运行要求
- Python 3.9+

## 虚拟环境管理 (使用uv)

### 安装uv
```bash
pip install uv
```

### 创建并激活环境
#### Windows (PowerShell)
```powershell
uv venv .venv
.venv\Scripts\Activate.ps1
```

#### macOS/Linux
```bash
uv venv .venv
source .venv/bin/activate
```

### 安装依赖
```bash
uv pip install -r requirements.txt
```

### 退出环境
```bash
deactivate
```

## 跨平台启动方式

### Windows (PowerShell)
```powershell
# 在项目根目录执行
cd python-src
python main.py
```

### macOS/Linux
```bash
# 在项目根目录执行
cd python-src && python main.py
```

## 打包可执行文件
```bash
uv pip install pyinstaller
pyinstaller --onefile --name FeedDai main.py
```

## 控制方式
- 方向键：移动
- Q：退出游戏
- C：重新开始

[返回主文档](../README.md)