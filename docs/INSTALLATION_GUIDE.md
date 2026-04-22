# Installation Guide - Lost and Found System

## Table of Contents

1. [Installation on Your Machine](#installation-on-your-machine)
2. [Installation on Another Person's Machine](#installation-on-another-persons-machine)
3. [Platform-Specific Instructions](#platform-specific-instructions)
4. [Troubleshooting](#troubleshooting)
5. [Database Management](#database-management)

---

## Installation on Your Machine

### Prerequisites Check

Before starting, verify you have the required software:

```bash
# Check Java version (must be 17 or higher)
java -version

# Check Maven version (must be 3.6 or higher)
mvn -version
```

If either command fails, follow the installation steps below.

### Step 1: Install Java JDK 17

#### Windows

1. Download JDK 17 from: https://www.oracle.com/java/technologies/downloads/#java17
2. Run the installer (.exe file)
3. Follow installation wizard
4. Add to PATH:
   - Right-click "This PC" → Properties
   - Advanced System Settings → Environment Variables
   - Add `C:\Program Files\Java\jdk-17\bin` to PATH
5. Verify: `java -version`

#### macOS

```bash
# Using Homebrew
brew install openjdk@17

# Add to PATH
echo 'export PATH="/usr/local/opt/openjdk@17/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc

# Verify
java -version
```

#### Linux (Ubuntu/Debian)

```bash
# Install OpenJDK 17
sudo apt update
sudo apt install openjdk-17-jdk

# Verify
java -version
```

### Step 2: Install Apache Maven

#### Windows

1. Download Maven from: https://maven.apache.org/download.cgi
2. Extract to `C:\Program Files\Apache\maven`
3. Add to PATH:
   - Add `C:\Program Files\Apache\maven\bin` to PATH
4. Verify: `mvn -version`

#### macOS

```bash
# Using Homebrew
brew install maven

# Verify
mvn -version
```

#### Linux (Ubuntu/Debian)

```bash
# Install Maven
sudo apt update
sudo apt install maven

# Verify
mvn -version
```

### Step 3: Set Up the Project

1. **Navigate to project directory:**
   ```bash
   cd /path/to/lost-found-system
   ```

2. **Clean and build:**
   ```bash
   mvn clean install
   ```
   
   This will:
   - Download all dependencies
   - Compile the source code
   - Run tests
   - Package the application

3. **Run the application:**
   ```bash
   mvn javafx:run
   ```

4. **First run setup:**
   - Application creates database at `~/.lostfound/lostfound.db`
   - Admin account is created automatically
   - Login with: admin@chuka.ac.ke / admin123!

### Step 4: Verify Installation

1. Application window should appear
2. Login screen should be visible
3. Try logging in with admin credentials
4. Dashboard should load successfully

---

## Installation on Another Person's Machine

### Quick Setup Package

To transfer the project to another machine, you need:

1. **Project Files:**
   - Complete project folder
   - OR zip file of the project

2. **Prerequisites:**
   - Java JDK 17
   - Apache Maven 3.6+

### Transfer Methods

#### Method 1: USB Drive

1. Copy entire project folder to USB drive
2. On target machine:
   ```bash
   # Copy from USB to local directory
   cp -r /path/to/usb/lost-found-system ~/Projects/
   cd ~/Projects/lost-found-system
   mvn clean install
   mvn javafx:run
   ```

#### Method 2: Git Repository

1. Push to Git repository:
   ```bash
   git init
   git add .
   git commit -m "Initial commit"
   git remote add origin <repository-url>
   git push -u origin main
   ```

2. On target machine:
   ```bash
   git clone <repository-url>
   cd lost-found-system
   mvn clean install
   mvn javafx:run
   ```

#### Method 3: Zip File

1. Create zip file:
   ```bash
   # Exclude target and logs folders
   zip -r lost-found-system.zip lost-found-system/ -x "*/target/*" "*/logs/*"
   ```

2. On target machine:
   ```bash
   unzip lost-found-system.zip
   cd lost-found-system
   mvn clean install
   mvn javafx:run
   ```

### Step-by-Step for New Machine

1. **Install Prerequisites** (see Step 1 & 2 above)

2. **Copy Project Files**
   - Transfer project folder to new machine
   - Place in accessible location (e.g., Desktop, Documents)

3. **Open Terminal/Command Prompt**
   ```bash
   cd /path/to/lost-found-system
   ```

4. **Build Project**
   ```bash
   mvn clean install
   ```
   
   **Note:** First build may take 5-10 minutes to download dependencies

5. **Run Application**
   ```bash
   mvn javafx:run
   ```

6. **Login**
   - Email: admin@chuka.ac.ke
   - Password: admin123!

### Important Notes for New Machine

- Database is created fresh (no existing data)
- Admin account is auto-created on first run
- Images folder is created at `~/.lostfound/images/`
- Logs are stored in project's `logs/` folder
- Internet connection required for first build (Maven dependencies)

---

## Platform-Specific Instructions

### Windows 10/11

#### Using Command Prompt

```cmd
cd C:\Users\YourName\Desktop\lost-found-system
mvn clean install
mvn javafx:run
```

#### Using PowerShell

```powershell
cd C:\Users\YourName\Desktop\lost-found-system
mvn clean install
mvn javafx:run
```

#### Common Windows Issues

1. **"mvn is not recognized"**
   - Maven not in PATH
   - Solution: Add Maven bin folder to PATH environment variable

2. **"JAVA_HOME not set"**
   - Set JAVA_HOME environment variable
   - Point to JDK installation directory

3. **Permission denied**
   - Run Command Prompt as Administrator

### macOS

#### Using Terminal

```bash
cd ~/Desktop/lost-found-system
mvn clean install
mvn javafx:run
```

#### Common macOS Issues

1. **"command not found: mvn"**
   - Install Maven: `brew install maven`

2. **"command not found: java"**
   - Install JDK: `brew install openjdk@17`

3. **Security warning**
   - Go to System Preferences → Security & Privacy
   - Allow the application to run

### Linux (Ubuntu/Debian)

#### Using Terminal

```bash
cd ~/Desktop/lost-found-system
mvn clean install
mvn javafx:run
```

#### Common Linux Issues

1. **Missing dependencies**
   ```bash
   sudo apt update
   sudo apt install openjdk-17-jdk maven
   ```

2. **Permission issues**
   ```bash
   chmod +x mvnw
   ./mvnw clean install
   ```

3. **Display issues**
   - Ensure X11 is running
   - Check DISPLAY variable: `echo $DISPLAY`

---

## Troubleshooting

### Build Failures

#### Problem: "Failed to execute goal"

**Solution:**
```bash
# Clean Maven cache
mvn clean
rm -rf ~/.m2/repository

# Rebuild
mvn clean install -U
```

#### Problem: "Dependencies could not be resolved"

**Solution:**
- Check internet connection
- Try again (Maven may be downloading)
- Clear Maven cache and retry

#### Problem: "Compilation failure"

**Solution:**
- Verify Java version: `java -version` (must be 17+)
- Check JAVA_HOME: `echo $JAVA_HOME`
- Clean and rebuild: `mvn clean compile`

### Runtime Errors

#### Problem: "JavaFX runtime components are missing"

**Solution:**
- JavaFX is included in pom.xml
- Run: `mvn clean install` then `mvn javafx:run`

#### Problem: "Database locked"

**Solution:**
```bash
# Close all instances of the application
# Delete database file
rm ~/.lostfound/lostfound.db
# Restart application (database will be recreated)
```

#### Problem: "Application won't start"

**Solution:**
1. Check logs in `logs/application.log`
2. Verify Java version
3. Try: `mvn clean install -DskipTests`
4. Run: `mvn javafx:run`

### Performance Issues

#### Problem: "Application is slow"

**Solution:**
- Increase Java heap size:
  ```bash
  export MAVEN_OPTS="-Xmx1024m"
  mvn javafx:run
  ```

#### Problem: "Images not loading"

**Solution:**
- Check `~/.lostfound/images/` exists
- Verify disk space
- Check file permissions

---

## Database Management

### Database Location

- **Windows:** `C:\Users\YourName\.lostfound\lostfound.db`
- **macOS:** `/Users/YourName/.lostfound/lostfound.db`
- **Linux:** `/home/yourname/.lostfound/lostfound.db`

### Resetting the Database

To start fresh with a clean database:

```bash
# Stop the application first

# Windows
del %USERPROFILE%\.lostfound\lostfound.db

# macOS/Linux
rm ~/.lostfound/lostfound.db

# Restart application - database will be recreated
mvn javafx:run
```

### Backing Up Data

```bash
# Create backup
cp ~/.lostfound/lostfound.db ~/.lostfound/lostfound_backup_$(date +%Y%m%d).db

# Restore from backup
cp ~/.lostfound/lostfound_backup_20260407.db ~/.lostfound/lostfound.db
```

### Viewing Database Contents

Use SQLite Browser:
1. Download from: https://sqlitebrowser.org/
2. Open `~/.lostfound/lostfound.db`
3. Browse tables and data

---

## Creating a Standalone Package

### For Distribution

To create a package that doesn't require Maven:

```bash
# Build JAR with dependencies
mvn clean package

# JAR file created at:
# target/lost-found-system-1.0.0.jar

# Run without Maven:
java -jar target/lost-found-system-1.0.0.jar
```

### For Demonstration

1. Build the project: `mvn clean install`
2. Copy entire project folder
3. On demo machine:
   - Install Java 17
   - Run: `mvn javafx:run`

---

## System Requirements Summary

### Minimum Requirements

- **CPU:** Intel Core i3 or equivalent
- **RAM:** 4GB
- **Storage:** 500MB free space
- **OS:** Windows 10, macOS 10.14, Ubuntu 18.04 or newer
- **Java:** JDK 17 or higher
- **Maven:** 3.6 or higher
- **Display:** 1280x800 resolution

### Recommended Requirements

- **CPU:** Intel Core i5 or better
- **RAM:** 8GB
- **Storage:** 1GB free space
- **Display:** 1920x1080 resolution
- **Internet:** For initial Maven dependency download

---

## Quick Reference Commands

### Build and Run

```bash
# Full build
mvn clean install

# Run application
mvn javafx:run

# Run tests only
mvn test

# Skip tests
mvn clean install -DskipTests

# Clean build artifacts
mvn clean
```

### Troubleshooting Commands

```bash
# Check Java version
java -version

# Check Maven version
mvn -version

# View Maven dependencies
mvn dependency:tree

# Update dependencies
mvn clean install -U

# Verbose output
mvn javafx:run -X
```

---

## Support and Contact

For installation issues:

1. Check this guide thoroughly
2. Review error messages in terminal
3. Check `logs/application.log`
4. Contact Team Phoenix members

**Team Phoenix:**
- Daniella Olive (EB1/66803/23)
- Yasmin Ali Noor (EB1/66810/23)
- Kevin Kimani (EB1/61296/22)
- Keith Mukabi (EB1/61384/22)
- Gerald Gaturu (EB1/68998/23)
- Danson Kamathi (EB1/61338/22)
- Darius Rotich (EB1/68808/23)
- Leon Njoroge (EB1/66782/23)
- Frankline Onguti (EB1/66901/23)

Computer Science Department  
Chuka University

---

©2026 Team Phoenix - Computer Science Department - Chuka University
