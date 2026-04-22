# Chuka University Lost and Found System

A comprehensive JavaFX desktop application for managing lost and found items at Chuka University. The system features an intelligent dual-channel matching engine that combines text-based attribute matching with image similarity analysis to automatically connect lost items with found items.

## Project Information

**Institution:** Chuka University  
**Department:** Computer Science
**Academic Year:** 2025/2026  
**Date:** April 2026

### Team Members - Team Phoenix

1. Daniella Olive (EB1/66803/23)
2. Yasmin Ali Noor (EB1/66810/23)
3. Kevin Kimani (EB1/61296/22)
4. Keith Mukabi (EB1/61384/22)
5. Gerald Gaturu (EB1/68998/23)
6. Danson Kamathi (EB1/61338/22)
7. Darius Rotich (EB1/68808/23)
8. Leon Njoroge (EB1/66782/23)
9. Frankline Onguti (EB1/66901/23)

## Features

### Core Functionality

- **User Management**
  - Secure registration and authentication
  - Role-based access control (Admin/User)
  - Password hashing with SHA-256 and salt

- **Item Reporting**
  - Report lost items with detailed attributes
  - Report found items with verification data
  - Support for multiple images per item (up to 3)
  - Private verification questions for ownership proof

- **Intelligent Matching Engine**
  - Dual-channel matching: 60% text + 40% image similarity
  - Weighted attribute algorithm:
    - Category: 45%
    - Location: 20%
    - Brand: 15%
    - Color: 10%
    - Time proximity: 10%
  - Automatic match notifications
  - Configurable similarity threshold (65%)

- **Claim Verification Workflow**
  - 4-question verification system
  - Admin review and approval process
  - Secure ownership verification

- **Administrative Panel**
  - System-wide statistics and analytics
  - User management
  - Item oversight and archiving
  - Verification request management

### Technical Features

- **Architecture:** Three-layer architecture (Presentation, Application, Data)
- **Design Pattern:** DAO (Data Access Object) pattern
- **Database:** SQLite with automatic schema initialization
- **UI Framework:** JavaFX 17 with custom CSS styling
- **Security:** SHA-256 password hashing with salt
- **Logging:** SLF4J with Logback
- **Build Tool:** Maven

## System Requirements

### Software Requirements

- **Java Development Kit (JDK):** Version 17 or higher
- **Apache Maven:** Version 3.6 or higher
- **Operating System:** Windows 10/11, macOS, or Linux

### Hardware Requirements

- **Processor:** Intel Core i3 or equivalent
- **RAM:** Minimum 4GB (8GB recommended)
- **Storage:** 500MB free disk space
- **Display:** 1280x800 minimum resolution

## Installation Guide

### Prerequisites

1. **Install Java JDK 17**
   - Download from: https://www.oracle.com/java/technologies/downloads/
   - Verify installation: `java -version`

2. **Install Apache Maven**
   - Download from: https://maven.apache.org/download.cgi
   - Verify installation: `mvn -version`

### Installation Steps

1. **Clone or Extract the Project**
   ```bash
   cd /path/to/project
   ```

2. **Build the Project**
   ```bash
   mvn clean install
   ```

3. **Run the Application**
   ```bash
   mvn javafx:run
   ```

### First-Time Setup

On first run, the system will automatically:
- Create the SQLite database at `~/.lostfound/lostfound.db`
- Initialize the database schema
- Create the default admin account

**Default Admin Credentials:**
- Email: `admin@chuka.ac.ke`
- Password: `admin123!`

**Important:** Change the admin password after first login for security.

## User Guide

### For Regular Users

1. **Registration**
   - Launch the application
   - Click "Register" on the login screen
   - Fill in your details (full name, email, phone, password)
   - Click "Register" to create your account

2. **Reporting a Lost Item**
   - Login to your account
   - Click "Report Lost Item" on the dashboard
   - Fill in all required details:
     - Category (Electronics, Documents, Accessories, Keys, Clothing, Other)
     - Description
     - Location where lost
     - Date and time
     - Brand/model (if applicable)
     - Color
     - Serial number (if applicable)
   - Add up to 3 images
   - Answer private verification questions
   - Submit the report

3. **Reporting a Found Item**
   - Click "Report Found Item" on the dashboard
   - Fill in item details
   - Add images if available
   - Submit the report
   - System automatically searches for matches

4. **Viewing Matches**
   - Check the notification badge on the dashboard
   - Click "Notifications" to view potential matches
   - Review match details and similarity scores
   - Click "Claim This Item" to start verification

5. **Claiming an Item**
   - Answer the 4 verification questions
   - Submit your claim
   - Wait for admin approval
   - Check "My Reports" for claim status

### For Administrators

1. **Login**
   - Use admin credentials to login
   - Admin dashboard shows system-wide statistics

2. **Administrator Panel**
   - Click "Administrator Panel" on the dashboard
   - View all items, users, and pending verifications
   - Use tabs to navigate between sections

3. **Managing Verifications**
   - Go to "Verifications" tab
   - Review claimant answers
   - Click "View Details" to see full information
   - Approve or reject claims with notes

4. **User Management**
   - Go to "Users" tab
   - View all registered users
   - Activate/deactivate user accounts
   - Promote users to admin (if needed)

5. **Item Management**
   - Go to "Items" tab
   - Search and filter items
   - View item details
   - Archive resolved items

## Project Structure

```
lost-found-system/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── ke/chuka/university/lostfound/
│   │   │       ├── controller/          # UI Controllers
│   │   │       ├── data/                # Data Access Layer
│   │   │       │   └── dao/             # DAO Implementations
│   │   │       ├── domain/              # Domain Models
│   │   │       ├── service/             # Business Logic
│   │   │       ├── util/                # Utility Classes
│   │   │       └── LostFoundApplication.java
│   │   └── resources/
│   │       ├── css/                     # Stylesheets
│   │       ├── fxml/                    # UI Layouts
│   │       └── logback.xml              # Logging Config
│   └── test/
│       └── java/                        # Unit Tests
├── docs/                                # Documentation
├── logs/                                # Application Logs
├── pom.xml                              # Maven Configuration
└── README.md                            # This File
```

## Database Schema

The system uses SQLite with the following main tables:

- **users:** User accounts and authentication
- **items:** Lost and found item records
- **item_images:** Item photographs
- **locations:** Campus locations
- **matches:** Item match records
- **verifications:** Ownership verification requests

## Testing

### Running Tests

```bash
mvn test
```

### Test Scenarios

The system includes comprehensive test scenarios for:
- User authentication
- Item reporting
- Matching algorithm
- Verification workflow
- Admin functions

See `docs/USER_GUIDE.md` for detailed test cases.

## Troubleshooting

### Common Issues

1. **Application won't start**
   - Verify Java 17 is installed: `java -version`
   - Check Maven is installed: `mvn -version`
   - Try: `mvn clean install` then `mvn javafx:run`

2. **Database errors**
   - Delete `~/.lostfound/lostfound.db`
   - Restart the application (database will be recreated)

3. **Login issues**
   - Use default admin credentials: admin@chuka.ac.ke / admin123!
   - Check caps lock is off
   - Ensure email format is correct

4. **Images not loading**
   - Check `~/.lostfound/images/` directory exists
   - Ensure sufficient disk space
   - Verify image file formats (JPG, PNG supported)

## Security Considerations

- Passwords are hashed using SHA-256 with unique salts
- Private verification data is stored separately
- Admin access is role-based and restricted
- Session management prevents unauthorized access
- Input validation prevents SQL injection

## Performance Optimization

- Database connection pooling
- Image caching for faster loading
- Lazy loading of large datasets
- Indexed database queries
- Optimized matching algorithm

## Future Enhancements

- Email notifications for matches
- SMS alerts for claim approvals
- Mobile application version
- Advanced image recognition using ML
- Multi-language support
- Export reports to PDF
- Integration with university ID system

## License

This project is developed as an academic project for Chuka University.  
©2026 Team Phoenix - Computer Science Department

## Contact

For questions or support regarding this project:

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

Computer Science Department  
Chuka University

---

**Note:** This is an academic project developed for educational purposes as part of the Final Year Project requirement for the Bachelor of Science in Computer Science program at Chuka University.
