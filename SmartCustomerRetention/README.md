# SmartRetain - Smart Customer Retention System

A Java Swing desktop application for shopkeepers to manage customers, products, purchases and reorder follow-ups. It uses only the Java standard library (no external framework).

## Roles

- **Super Admin**: platform-level account directory and login activity monitoring.
- **Shopkeeper**: signs up and manages their own customers, products, purchases and follow-up list.

Each shopkeeper's data is stored separately in `data/<username>/`:
- `customers.csv`
- `products.csv`
- `purchases.csv`

This separation prevents one shopkeeper's records from being loaded into another shopkeeper's workspace on the same local installation.

## Requirements

- JDK 11 or newer (JDK 17 recommended)
- Visual Studio Code (optional; any Java-capable editor works)

## Run in VS Code (Windows)

1. Extract the ZIP to a normal folder, for example `Documents\SmartRetain`.
2. Open VS Code.
3. Select **File > Open Folder** and choose the extracted `SmartCustomerRetention` folder.
4. Open **Terminal > New Terminal**.
5. Run:

   ```powershell
   .\run.bat
   ```

6. The login window will open.

If PowerShell says `run.bat is not recognized`, use ` .\run.bat ` (include the `.` and backslash).

## Login

- Super Admin username: `admin`
- Super Admin password: `admin123`
- Shopkeepers: select **Create an Account**, register, then log in with the new account.

## Run manually

From the project folder:

```powershell
javac -encoding UTF-8 -d out src\*.java
java -cp out LoginFrame
```

## Notes

- The Super Admin credentials are demo credentials for an academic project. Change them before any real deployment.
- `users.csv` and `login_activity.csv` are stored in the project root.
- Shopkeeper data is saved automatically after each add, edit, or delete operation.
- Keep the `data` folder when backing up the project; it contains shopkeeper records.
- This is a local desktop demonstration, not a network-hosted multi-device service. For production use, add a database, stronger account administration, backups and security hardening.
