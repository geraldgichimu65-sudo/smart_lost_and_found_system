# Project Summary - Lost and Found System

## Quick Start

### For Your Machine
```bash
cd /path/to/lost-found-system
mvn clean install
mvn javafx:run
```

### For Another Machine
1. Install Java JDK 17
2. Install Apache Maven 3.6+
3. Copy project folder
4. Run: `mvn clean install` then `mvn javafx:run`

### Default Login
- Email: `admin@chuka.ac.ke`
- Password: `admin123!`

---

## Project Structure

```
lost-found-system/
├── README.md                    # Main project documentation
├── pom.xml                      # Maven configuration
├── docs/
│   ├── USER_GUIDE.md           # Complete user manual
│   └── INSTALLATION_GUIDE.md   # Setup instructions
├── src/
│   ├── main/
│   │   ├── java/               # Source code
│   │   └── resources/          # FXML, CSS, configs
│   └── test/                   # Unit tests
├── logs/                       # Application logs
└── target/                     # Build output (generated)
```

---

## Documentation Files

1. **README.md** (Root)
   - Project overview
   - Features and architecture
   - Quick installation guide
   - System requirements
   - Team information

2. **docs/USER_GUIDE.md**
   - Complete user manual
   - Step-by-step instructions
   - Test scenarios
   - FAQ and troubleshooting
   - Admin functions

3. **docs/INSTALLATION_GUIDE.md**
   - Detailed installation steps
   - Platform-specific instructions
   - Transfer to another machine
   - Database management
   - Troubleshooting guide

---

## Key Features

### For Users
- Report lost/found items
- Automatic matching (65% threshold)
- Image upload (up to 3 per item)
- Claim verification workflow
- Real-time notifications

### For Administrators
- System-wide statistics
- User management
- Verification approval
- Item oversight
- Analytics dashboard

---

## Technical Stack

- **Language:** Java 17
- **UI Framework:** JavaFX 17
- **Build Tool:** Maven
- **Database:** SQLite
- **Architecture:** 3-layer (MVC pattern)
- **Design Pattern:** DAO
- **Security:** SHA-256 + salt
- **Logging:** SLF4J + Logback

---

## Matching Algorithm

### Dual-Channel Approach
- **Text Matching:** 60%
  - Category: 45%
  - Location: 20%
  - Brand: 15%
  - Color: 10%
  - Time: 10%
- **Image Matching:** 40%
  - Color histogram comparison
  - Feature detection

### Threshold
- Minimum 65% similarity to show match
- Serial number match = automatic 100%

---

## Database Schema

### Main Tables
- **users:** Authentication and profiles
- **items:** Lost and found records
- **item_images:** Photo storage
- **locations:** Campus locations
- **matches:** Match records
- **verifications:** Claim requests

### Location
- Windows: `C:\Users\[User]\.lostfound\lostfound.db`
- macOS/Linux: `~/.lostfound/lostfound.db`

---

## Testing

### Test Scenarios Included

1. **High Match (95-100%)**
   - Lost iPhone with serial number
   - Found iPhone with same serial

2. **Medium Match (75-85%)**
   - Lost Nike backpack
   - Found Nike backpack, same location

3. **Low Match (Below 65%)**
   - Different items, won't show as match

### Running Tests
```bash
mvn test
```

---

## Common Commands

```bash
# Build project
mvn clean install

# Run application
mvn javafx:run

# Run tests
mvn test

# Skip tests
mvn clean install -DskipTests

# Clean build
mvn clean

# Package JAR
mvn package
```

---

## Troubleshooting Quick Fixes

### Won't Start
```bash
mvn clean install
mvn javafx:run
```

### Database Issues
```bash
# Delete database (will be recreated)
rm ~/.lostfound/lostfound.db
```

### Build Errors
```bash
# Clear Maven cache
rm -rf ~/.m2/repository
mvn clean install -U
```

---

## Submission Checklist

- ✅ Complete source code
- ✅ Maven configuration (pom.xml)
- ✅ Professional README
- ✅ User guide
- ✅ Installation guide
- ✅ Test scenarios
- ✅ Clean project structure
- ✅ Working application
- ✅ Admin account auto-creation
- ✅ Database auto-initialization

---

## Team Information

**Team Phoenix Members:**
1. Daniella Olive (EB1/66803/23)
2. Yasmin Ali Noor (EB1/66810/23)
3. Kevin Kimani (EB1/61296/22)
4. Keith Mukabi (EB1/61384/22)
5. Gerald Gaturu (EB1/68998/23)
6. Danson Kamathi (EB1/61338/22)
7. Darius Rotich (EB1/68808/23)
8. Leon Njoroge (EB1/66782/23)
9. Frankline Onguti (EB1/66901/23)

**Institution:** Chuka University  
**Department:** Computer Science  
**Project:** Final Year Project  
**Year:** 2025/2026

---

## License

©2026 Team Phoenix - Computer Science Department - Chuka University

This is an academic project developed for educational purposes.

---

## Quick Links

- Main Documentation: `README.md`
- User Manual: `docs/USER_GUIDE.md`
- Installation: `docs/INSTALLATION_GUIDE.md`
- Source Code: `src/main/java/`
- Tests: `src/test/java/`

---

**Note:** This project is ready for submission and demonstration. All documentation is complete and the system is fully functional.
