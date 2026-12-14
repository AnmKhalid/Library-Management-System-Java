# Library Management System (Java Swing)

A desktop-based Library Management System developed in Java Swing as an academic Object-Oriented Programming project. It provides separate Admin and Normal User workflows and stores records locally in text files.

## Screenshots

### Login and registration

![Login screen](LMS_SYSTEM/screenshots/01-login.png)

![New user registration](LMS_SYSTEM/screenshots/02-registration.png)

### Normal User dashboard and operations

![Normal User dashboard](LMS_SYSTEM/screenshots/03-user-dashboard.png)

![Search books](LMS_SYSTEM/screenshots/04-search-book.png)

![Place an order](LMS_SYSTEM/screenshots/05-place-order.png)

![Borrow a book](LMS_SYSTEM/screenshots/06-borrow-book.png)

![Calculate a fine](LMS_SYSTEM/screenshots/07-calculate-fine.png)

![Return a book](LMS_SYSTEM/screenshots/08-return-book.png)

### Admin dashboard and operations

![Admin login with demo credentials](LMS_SYSTEM/screenshots/09-admin-login.png)

![Admin dashboard](LMS_SYSTEM/screenshots/10-admin-dashboard.png)

![Add a new book](LMS_SYSTEM/screenshots/11-admin-add-book.png)

![Delete a book](LMS_SYSTEM/screenshots/12-admin-delete-book.png)

![Search book result](LMS_SYSTEM/screenshots/13-admin-search-book-result.png)

## Features

### Admin
- View the book collection.
- Add new books with author, publisher, collection address, quantity, price and borrowing-copy information.
- Delete books.
- Search for books.
- View user orders.
- Delete all application data (use with care).

### Normal User
- Create an account and log in.
- View and search books.
- Place book orders.
- Borrow available books.
- Calculate overdue fines.
- Return borrowed books.

## Technical highlights

- Java Swing graphical user interface.
- Object-oriented design using abstraction, inheritance, polymorphism, encapsulation and interfaces.
- Local file-based persistence using text files in the `data/` directory.
- Separate Admin and Normal User menus.
- Input validation for key registration, book and order fields.

## Requirements

- JDK 8 or newer.
- Windows, macOS or Linux with a graphical desktop environment.
- No database server or third-party library is required.

## Run in VS Code (Windows PowerShell)

1. Extract the ZIP file.
2. Open the extracted `LMSYSTEMBOB` folder in VS Code.
3. Open **Terminal → New Terminal**.
4. Run:

```powershell
javac -d out src\*.java
java -cp out Library.Main
```

Alternatively, on Windows, double-click `run.bat`.

Run the commands from the project root (the folder containing `src`). The application uses the current working directory for its `data/` folder, so launch it from the project root to keep using the same records.

## Default Admin account

A demo Admin account is preloaded in `data/Users.txt`.

| Field | Value |
|---|---|
| Name | Library Admin |
| Email | `admin@gmail.com` |
| Phone Number | `03001234567` |
| Password | Not used |

On the login screen, enter the phone number and email above. The current application does not have a password field.

New accounts created through **New User** are Normal User accounts. The demo Admin account is intended only for demonstrating the project. It is not secure authentication for real-world use.

**Important:** Keep `data/Users.txt` to retain the default Admin account. Removing or replacing this file removes the preloaded account.

## Data files

The application uses the following files under `data/`:

- `Users.txt` — registered users and roles.
- `Books.txt` — book records.
- `Orders.txt` — order records.
- `Borrowings.txt` — borrowing and return records.

Keep a backup of the `data/` folder if you want to preserve records. The Admin **Delete all data** option clears application data.

## Limitations

- This is an educational desktop prototype, not a production library platform.
- Login is based on phone number and email; passwords and secure authentication are not implemented.
- Data is stored in plain text files. Do not use real sensitive personal information.
- Orders are recorded locally; no payment gateway is connected.
- Fine amounts are calculated by the application; no actual payment is processed.

## Project structure

```text
LMSYSTEMBOB/
├── src/                 # Java source files
├── screenshots/         # Login, user and admin screenshots
├── data/                # Local text-file records
├── run.bat              # Windows compile-and-run script
├── README.md
└── .gitignore
```

## Academic project

A Java OOP semester project demonstrating a GUI-based library workflow, role-specific dashboards, book inventory management, ordering, borrowing, returns and local data persistence.
