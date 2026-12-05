# How to Set Up and Run BitChord on Windows (Beginner Guide)

This guide shows you the easiest ways to open **BitChord** like a normal Windows app—no coding or developer tools required.

---

## Way 1: Install BitChord Permanently (Easiest & Recommended)

Do this if you want BitChord in your Windows **Start Menu** just like any other installed program.

1. Open **File Explorer** and go to this folder inside your BitChord download:
   `desktopApp\build\compose\binaries\main\exe\`
2. Double-click **`BitChord-1.8.29.exe`**.
3. Follow the on-screen installer steps (it installs only for your Windows account, so it will not ask for an administrator password).
4. Once finished, press the **Windows key**, type **BitChord**, and click it to open.

> **Tip:** After installing this way, BitChord is saved inside Windows, so you can even delete the downloaded source folder later if you want.

---

## Way 2: Run Without Installing (Using the Desktop Icon)

A ready-to-run version of BitChord is already built here:
`desktopApp\build\compose\binaries\main\app\BitChord\BitChord.exe`

### Open it right away
- Double-click the **BitChord** shortcut on your **Desktop** (or double-click `BitChord.exe` inside the folder above).
- No black command window or developer terminal will appear.

### How to add the Desktop icon yourself (if you ever need to re-add it)
1. Open the folder `desktopApp\build\compose\binaries\main\app\BitChord\` in **File Explorer**.
2. Right-click **`BitChord.exe`**.
3. Click **Show more options** (on Windows 11) → **Send to** → **Desktop (create shortcut)**.
4. Go to your Desktop, right-click the new shortcut → **Rename** → type `BitChord`.
5. *(Optional)* Right-click the Desktop shortcut → **Show more options** → **Pin to taskbar** or **Pin to Start** so it's always one click away.

### Want to move it somewhere cleaner (like `D:\Apps\BitChord`)?
1. Copy the **entire** `BitChord` folder (`desktopApp\build\compose\binaries\main\app\BitChord`)—not just `BitChord.exe` by itself, because it needs the `app` and `runtime` folders next to it.
2. Paste it wherever you like (for example `D:\Apps\BitChord`).
3. Right-click `BitChord.exe` inside that new folder → **Send to** → **Desktop (create shortcut)**.

---

## Way 3: Using `BitChord.bat` (Backup Launcher)

Inside the main project folder there is a file called **`BitChord.bat`**.
- Double-clicking **`BitChord.bat`** opens `BitChord.exe` and immediately closes the command window.
- If the `build` folder is ever deleted, `BitChord.bat` will automatically rebuild `BitChord.exe` using Java 21 and then open it.

---

## If You Download a Newer Version From GitHub Later

If you download a fresh copy of the project in the future and need to build `BitChord.exe` or the installer again:

1. Open **PowerShell** inside the main BitChord folder (right-click an empty spot in the folder → **Open in Terminal**).
2. Copy and paste these two lines (replacing the path with your local **Java 21** folder, which Gradle requires):
   ```powershell
   $env:JAVA_HOME = "C:\path\to\jdk-21"
   $env:Path = "$env:JAVA_HOME\bin;" + $env:Path
   ```
3. Run **one** of these commands:
   - **To create the standalone `BitChord.exe`:**
     ```powershell
     .\gradlew.bat :desktopApp:createDistributable
     ```
   - **To create the Windows installer (`BitChord-1.8.29.exe`):**
     ```powershell
     .\gradlew.bat :desktopApp:packageExe
     ```
4. Once it says `BUILD SUCCESSFUL`, follow **Way 1** or **Way 2** above!
