# Lost and Found System - User Guide

## Table of Contents

1. [Getting Started](#getting-started)
2. [User Registration](#user-registration)
3. [Reporting Items](#reporting-items)
4. [Viewing Matches](#viewing-matches)
5. [Claiming Items](#claiming-items)
6. [Administrator Functions](#administrator-functions)
7. [Test Scenarios](#test-scenarios)

---

## Getting Started

### System Requirements

- Java JDK 17 or higher
- Apache Maven 3.6 or higher
- Windows 10/11, macOS, or Linux
- Minimum 4GB RAM
- 500MB free disk space

### Running the Application

1. Open terminal/command prompt
2. Navigate to project directory
3. Run: `mvn javafx:run`
4. Wait for the application window to appear (30-60 seconds on first run)

### Default Admin Account

- **Email:** admin@chuka.ac.ke
- **Password:** admin123!

---

## User Registration

### Steps to Register

1. Launch the application
2. On the login screen, toggle to "Register"
3. Fill in the registration form:
   - **Full Name:** Your complete name
   - **Email:** Valid email address (used for login)
   - **Phone Number:** Format: +254XXXXXXXXX
   - **Password:** Minimum 8 characters
   - **Confirm Password:** Must match password
4. Click "Register"
5. On success, you'll be redirected to login

### Registration Tips

- Use a valid email you can remember
- Password must be at least 8 characters
- Phone number must start with +254
- All fields are required

---

## Reporting Items

### Reporting a Lost Item

1. **Login** to your account
2. Click **"Report Lost Item"** card on dashboard
3. Fill in the form:

   **Basic Information:**
   - Category: Select from dropdown (Electronics, Documents, etc.)
   - Description: Detailed description of the item
   - Location: Where you lost it
   - Date: When you lost it
   - Time: Approximate time

   **Item Details:**
   - Brand/Model: If applicable (e.g., "iPhone 13 Pro")
   - Primary Color: Main color of the item
   - Serial Number: If available (helps with matching)

   **Verification Questions (Private):**
   - Question 1: What was inside the item?
   - Question 2: Any unique markings or features?
   - Question 3: Where did you last use it?
   - Question 4: Any additional identifying information?

   **Images:**
   - Click "Choose Images" to add photos (up to 3)
   - Supported formats: JPG, PNG
   - Maximum 5MB per image

4. Click **"Submit Report"**
5. System automatically searches for matches

### Reporting a Found Item

1. Click **"Report Found Item"** card on dashboard
2. Fill in similar details as lost item
3. Add images if possible
4. Submit the report
5. System will notify users with matching lost items

### Tips for Better Matches

- Be specific in descriptions
- Include brand names and models
- Add serial numbers if available
- Upload clear images
- Specify exact location
- Provide accurate date and time

---

## Viewing Matches

### Notification Badge

- Red badge appears on "Notifications" button when matches are found
- Number indicates how many potential matches exist

### Viewing Match Details

1. Click **"Notifications"** button
2. View list of potential matches
3. Each match shows:
   - Item description
   - Match score (percentage)
   - Location found
   - Date found
   - Images (if available)

### Match Scores

- **90-100%:** Excellent match (likely your item)
- **80-89%:** Very good match
- **70-79%:** Good match
- **65-69%:** Possible match
- **Below 65%:** Not shown (below threshold)

---

## Claiming Items

### How to Claim

1. Go to **Notifications**
2. Find the item you want to claim
3. Click **"Claim This Item"**
4. Answer the 4 verification questions:
   - What was inside?
   - Unique markings?
   - Where last used?
   - Additional information?
5. Provide your contact information
6. Click **"Submit Claim"**

### After Claiming

1. Your claim is sent to administrators
2. Admin reviews your answers against the original report
3. Admin approves or rejects the claim
4. Check **"My Reports"** for status updates

### Claim Status

- **Pending:** Waiting for admin review
- **Approved:** You can collect the item
- **Rejected:** Answers didn't match

---

## Administrator Functions

### Accessing Admin Panel

1. Login with admin credentials
2. Click **"Administrator Panel"** on dashboard

### Admin Dashboard Statistics

- **Total Reports:** All items in the system
- **Active Matches:** Pending matches
- **Pending Verifications:** Claims awaiting review

### Managing Items

1. Go to **"Items"** tab
2. View all lost and found items
3. Use search to find specific items
4. Click item to view details
5. Archive resolved items

### Managing Verifications

1. Go to **"Verifications"** tab
2. View all pending claims
3. Click **"View Details"** on a claim
4. Review claimant's answers
5. Compare with original verification data
6. Click **"Approve"** or **"Reject"**
7. Add notes explaining your decision

### Managing Users

1. Go to **"Users"** tab
2. View all registered users
3. See user roles and status
4. Activate/deactivate accounts if needed

### System Overview

1. Click **"System Overview"** on dashboard
2. View comprehensive statistics:
   - Total items by category
   - Match success rate
   - Active users
   - Recent activity

---

## Test Scenarios

### Scenario 1: Lost iPhone (High Match)

**Lost Item Report:**
- Category: Electronics
- Description: Black iPhone 13 Pro with cracked screen protector
- Location: Library
- Brand: iPhone 13 Pro
- Color: Black
- Serial: IMEI123456789
- Verification: "Has blue case with CU sticker"

**Found Item Report:**
- Category: Electronics
- Description: Found black iPhone near study area
- Location: Library
- Brand: iPhone 13
- Color: Black
- Serial: IMEI123456789

**Expected Result:** 95-100% match (serial number match)

### Scenario 2: Lost Backpack (Medium Match)

**Lost Item Report:**
- Category: Accessories
- Description: Blue Nike backpack with laptop compartment
- Location: Cafeteria
- Brand: Nike
- Color: Blue
- Verification: "Name tag 'John Doe' inside"

**Found Item Report:**
- Category: Accessories
- Description: Blue backpack found on table
- Location: Cafeteria
- Brand: Nike
- Color: Blue

**Expected Result:** 75-85% match

### Scenario 3: Lost Student ID (High Match)

**Lost Item Report:**
- Category: Documents
- Description: Student ID card with photo
- Location: Lecture Block A
- Serial: EB1/66803/23
- Verification: "Photo shows person with glasses"

**Found Item Report:**
- Category: Documents
- Description: Found student ID near lecture hall
- Location: Lecture Block A
- Serial: EB1/66803/23

**Expected Result:** 100% match (serial number)

### Testing Claim Workflow

1. Report a lost item (as User A)
2. Report matching found item (as User B or Admin)
3. User A receives notification
4. User A claims the item
5. Admin reviews and approves
6. Both users notified of approval

---

## Frequently Asked Questions

### Q: How long does matching take?
**A:** Matching happens automatically within seconds of reporting a found item.

### Q: Can I edit a report after submission?
**A:** Currently, reports cannot be edited. Contact an admin if corrections are needed.

### Q: What if I don't have images?
**A:** Images are optional but recommended for better matching.

### Q: How do I know if my claim is approved?
**A:** Check "My Reports" section or wait for notification.

### Q: Can I report multiple items?
**A:** Yes, you can report as many items as needed.

### Q: What if the match score is low?
**A:** Matches below 65% are not shown. Try reporting with more details.

### Q: How secure is my verification data?
**A:** Verification answers are encrypted and only visible to admins during claim review.

### Q: Can I delete my account?
**A:** Contact an administrator to deactivate your account.

---

## Tips for Success

### For Reporting

- Be as detailed as possible
- Include serial numbers when available
- Upload clear, well-lit images
- Answer verification questions thoroughly
- Report items as soon as possible

### For Claiming

- Answer verification questions accurately
- Provide specific details
- Be honest in your responses
- Include contact information
- Be patient during admin review

### For Administrators

- Review claims promptly
- Compare answers carefully
- Provide clear rejection reasons
- Keep users informed
- Archive resolved items regularly

---

## Support

For technical issues or questions:

1. Check the troubleshooting section in README.md
2. Review this user guide
3. Contact system administrator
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

---

©2026 Team Phoenix - Computer Science Department - Chuka University
