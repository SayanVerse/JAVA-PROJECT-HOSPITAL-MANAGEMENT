# Hospital Management System

A small Java console application for managing hospital patients and doctors. It demonstrates object-oriented programming, a layered design, generic repositories, input validation, and basic create/read/update/delete (CRUD) operations.

## Contents

- [Requirements](#requirements)
- [Run the project](#run-the-project)
- [Project structure](#project-structure)
- [How the application works](#how-the-application-works)
- [Classes and methods](#classes-and-methods)
- [Validation and errors](#validation-and-errors)
- [Current limitations](#current-limitations)

## Requirements

- A JDK installed. JDK 17 or newer is recommended.
- PowerShell for the command below, or the Java extensions in VS Code.
- No external libraries, database, Maven, or Gradle are used.

The project uses Java's arrow-style `switch` cases, so it needs a modern JDK (Java 14 or newer).

## Run the project

Open the project folder `C:\Sayan Maiti_031\hms` in VS Code (not only an individual `.java` file). In its PowerShell terminal, compile all source files and start the application:

```powershell
javac -d out (Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object FullName)
if ($LASTEXITCODE -eq 0) { java -cp out hospital.Main }
```

The first command compiles the Java files into the `out` directory. The second runs `hospital.Main` only if compilation succeeded. The menu runs in the terminal; enter the displayed menu numbers to use it.

## Project structure

```text
hms/
├── README.md
├── run.txt                  # Saved run-command notes
├── out/                     # Generated .class files after compilation
├── .vscode/
│   └── settings.json
└── src/
    └── hospital/
        ├── Main.java
        ├── controller/
        │   └── HospitalController.java
        ├── exceptions/
        │   ├── DuplicateRecordException.java
        │   └── RecordNotFoundException.java
        ├── interfaces/
        │   └── IRepository.java
        ├── model/
        │   ├── Person.java
        │   ├── Patient.java
        │   └── Doctor.java
        ├── repository/
        │   ├── InMemoryRepository.java
        │   ├── PatientRepository.java
        │   └── DoctorRepository.java
        └── view/
            └── ConsoleView.java
```

`src` is the Java source root. The Java package names follow the directory structure; for example, `src/hospital/model/Patient.java` declares `package hospital.model`.

## How the application works

The application separates responsibilities into four layers:

1. **Entry point — `Main`** creates repositories, the controller, and the console view.
2. **View — `ConsoleView`** displays menus, reads terminal input, and prints results. It does not access repositories directly.
3. **Controller — `HospitalController`** provides patient and doctor operations to the view and delegates storage to repositories.
4. **Models and repositories** represent people and store their records in memory.

The setup and hand-off are:

```java
// File: src/hospital/Main.java
PatientRepository patientRepository = new PatientRepository();
DoctorRepository doctorRepository = new DoctorRepository();
HospitalController controller =
        new HospitalController(patientRepository, doctorRepository);

try (Scanner scanner = new Scanner(System.in)) {
    new ConsoleView(controller, scanner).start();
}
```

The user flow is:

```text
Main
  -> ConsoleView.start()
     -> Patient or Doctor menu
        -> read and validate terminal input
        -> create a Patient/Doctor, or request an operation
        -> HospitalController
        -> matching repository
        -> result or exception returned to ConsoleView
```

Patient and doctor records use separate repositories. Both repositories inherit the same generic CRUD implementation, but each knows how to obtain its entity's ID.

### Example: adding a patient

```java
// File: src/hospital/view/ConsoleView.java
Patient patient = new Patient(id, name, age, phone, ailment, blood);
controller.addPatient(patient);

// File: src/hospital/controller/HospitalController.java
public void addPatient(Patient patient) {
    patients.save(patient);
}

// File: src/hospital/repository/InMemoryRepository.java
ID id = idExtractor.apply(entity);
if (records.containsKey(id))
    throw new DuplicateRecordException("ID " + id + " already exists.");
records.put(id, entity);
```

The `Patient` constructor validates its values through its setters and the inherited `Person` setters before the controller saves it. If validation or saving fails, the view prints the error and returns to the menu.

## Classes and methods

The sections below list every constructor and method in the project source. Code snippets show the signatures and the most important logic; they are excerpts, not replacements for the source files.

### Application entry point

#### `Main`

**File:** `src/hospital/Main.java`

`main(String[] args)` is the program entry point. It creates fresh patient and doctor repositories, connects them to a `HospitalController`, creates a `Scanner` for console input, and starts `ConsoleView`. The try-with-resources block closes the scanner when the application exits.

```java
// File: src/hospital/Main.java
public static void main(String[] args)
```

### Console interface

#### `ConsoleView`

**File:** `src/hospital/view/ConsoleView.java`

The view owns the interaction loops and sends requests to the controller. It receives a controller and scanner in its constructor so the UI can use the same dependencies throughout the session.

| Method | Purpose |
|---|---|
| `ConsoleView(HospitalController, Scanner)` | Stores the controller and input reader. |
| `start()` | Shows the main menu, dispatches to patient/doctor menus, and exits on `0`. |
| `patientMenu()` | Repeats the patient submenu until the user chooses Back. |
| `doctorMenu()` | Repeats the doctor submenu until the user chooses Back. |
| `addPatient()` | Reads patient details, creates a `Patient`, and requests a save. |
| `updatePatient()` | Looks up the existing patient, reads replacement details, and requests an update using the same ID. |
| `addDoctor()` | Reads doctor details, creates a `Doctor`, and requests a save. |
| `updateDoctor()` | Looks up the existing doctor, reads replacement details, and requests an update using the same ID. |
| `showPatients(List<Patient>)` | Prints each patient's summary, or a message if the list is empty. |
| `showDoctors(List<Doctor>)` | Prints each doctor's summary, or a message if the list is empty. |
| `readInt(String)` | Prompts until the input can be parsed as a whole number. |
| `readText(String)` | Prompts until the trimmed input is not blank. |

Both entity menus support **Add**, **View all**, **Search by ID**, **Update**, **Delete**, and **Back**. Menu actions are wrapped in `try/catch (RuntimeException)` so a validation or repository error is printed rather than immediately terminating the menu.

```java
// File: src/hospital/view/ConsoleView.java
private int readInt(String prompt) {
    while (true) {
        System.out.print(prompt);
        String value = input.nextLine().trim();
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            System.out.println("Enter a valid whole number.");
        }
    }
}
```

`readInt` handles non-numeric input by asking again. It does not impose a range on IDs or menu choices; the menu switch handles unsupported choices.

### Controller

#### `HospitalController`

**File:** `src/hospital/controller/HospitalController.java`

The controller is the bridge between the view and the repositories. It keeps one repository for each entity type.

| Method | Purpose |
|---|---|
| `HospitalController(PatientRepository, DoctorRepository)` | Stores both repository dependencies. |
| `addPatient(Patient)` | Saves a patient. |
| `getPatients()` | Returns all patients. |
| `getPatient(int)` | Finds a patient; throws `RecordNotFoundException` if absent. |
| `updatePatient(int, Patient)` | Updates a patient by ID. |
| `deletePatient(int)` | Deletes a patient by ID. |
| `addDoctor(Doctor)` | Saves a doctor. |
| `getDoctors()` | Returns all doctors. |
| `getDoctor(int)` | Finds a doctor; throws `RecordNotFoundException` if absent. |
| `updateDoctor(int, Doctor)` | Updates a doctor by ID. |
| `deleteDoctor(int)` | Deletes a doctor by ID. |

The controller delegates CRUD work rather than storing records itself. Search converts an empty `Optional` into a domain-specific error:

```java
// File: src/hospital/controller/HospitalController.java
public Patient getPatient(int id) {
    return patients.findById(id)
            .orElseThrow(() ->
                    new RecordNotFoundException("Patient ID " + id + " was not found."));
}
```

The doctor search follows the same pattern with `doctors` and a doctor-specific message.

### Repository contract and storage

#### `IRepository<T, ID>`

**File:** `src/hospital/interfaces/IRepository.java`

This generic interface defines the operations expected from a repository. `T` is the entity type and `ID` is the type of its identifier.

```java
// File: src/hospital/interfaces/IRepository.java
void save(T entity);
List<T> findAll();
Optional<T> findById(ID id);
void update(ID id, T entity);
void delete(ID id);
```

`Optional<T>` represents a search that may not find a record. The interface itself does not decide how records are stored.

#### `InMemoryRepository<T, ID>`

**File:** `src/hospital/repository/InMemoryRepository.java`

This is the shared implementation of `IRepository`. A `LinkedHashMap<ID, T>` holds records in memory and preserves insertion order. A `Function<T, ID>` supplied at construction extracts an entity's ID.

| Method | Purpose |
|---|---|
| `InMemoryRepository(Function<T, ID>)` | Stores the ID-extraction function. |
| `save(T)` | Rejects an existing ID with `DuplicateRecordException`; otherwise stores the entity. |
| `findAll()` | Returns a new list containing the stored records. |
| `findById(ID)` | Returns the matching record as an `Optional`. |
| `update(ID, T)` | Requires the ID to exist and match the entity's ID, then replaces the stored entity. |
| `delete(ID)` | Removes the record; throws `RecordNotFoundException` if no record existed. |

```java
// File: src/hospital/repository/InMemoryRepository.java
public void update(ID id, T entity) {
    if (!records.containsKey(id))
        throw new RecordNotFoundException("No record found with ID " + id + ".");
    if (!id.equals(idExtractor.apply(entity)))
        throw new IllegalArgumentException("Entity ID must match searched ID.");
    records.put(id, entity);
}
```

`findAll()` returns a new list, not the map itself. `update` replaces the complete entity; the console therefore asks for all fields when updating.

#### `PatientRepository` and `DoctorRepository`

**Files:** `src/hospital/repository/PatientRepository.java`, `src/hospital/repository/DoctorRepository.java`

These are small, entity-specific subclasses of `InMemoryRepository`. Their constructors pass method references to the parent so it can extract IDs:

```java
// File: src/hospital/repository/PatientRepository.java
public PatientRepository() {
    super(Patient::getId);
}

// File: src/hospital/repository/DoctorRepository.java
public DoctorRepository() {
    super(Doctor::getId);
}
```

They inherit `save`, `findAll`, `findById`, `update`, and `delete`; neither class defines additional CRUD methods.

### Models and getters/setters

#### `Person`

**File:** `src/hospital/model/Person.java`

`Person` is an abstract base class for people managed by the system. It holds the shared fields: ID, name, age, and phone. `id` is `final`, so there is a getter but no setter. The constructor uses setters for the fields that need validation.

| Method | Purpose |
|---|---|
| `Person(int, String, int, String)` | Initializes ID and validates name, age, and phone via setters. |
| `getId()` | Returns the immutable ID. |
| `getName()` / `setName(String)` | Reads or validates and stores a nonblank, trimmed name. |
| `getAge()` / `setAge(int)` | Reads or validates and stores an age from 0 through 120. |
| `getPhone()` / `setPhone(String)` | Reads or validates and stores exactly 10 digits. |
| `getRole()` | Abstract method; each subtype supplies its role label. |
| `summary()` | Formats the shared person fields for display. |

```java
// File: src/hospital/model/Person.java
public void setPhone(String phone) {
    if (phone == null || !phone.matches("[0-9]{10}"))
        throw new IllegalArgumentException("Phone must contain exactly 10 digits.");
    this.phone = phone;
}

public abstract String getRole();
```

This is an example of **inheritance** (Patient and Doctor extend Person) and **polymorphism** (`summary()` calls each subtype's `getRole()`).

#### `Patient`

**File:** `src/hospital/model/Patient.java`

`Patient` extends `Person` with `ailment` and `bloodGroup`.

| Method | Purpose |
|---|---|
| `Patient(int, String, int, String, String, String)` | Initializes shared person data and validates ailment and blood group. |
| `getAilment()` / `setAilment(String)` | Reads or validates and stores a nonblank, trimmed ailment. |
| `getBloodGroup()` / `setBloodGroup(String)` | Reads or validates one of the eight standard ABO/Rh groups; stores it in uppercase. |
| `getRole()` | Returns `"PATIENT"`. |
| `summary()` | Adds ailment and blood group to the shared person summary. |

```java
// File: src/hospital/model/Patient.java
public void setBloodGroup(String bloodGroup) {
    if (bloodGroup == null || !bloodGroup.matches("(?i)A\\+|A-|B\\+|B-|AB\\+|AB-|O\\+|O-"))
        throw new IllegalArgumentException("Enter a valid blood group.");
    this.bloodGroup = bloodGroup.toUpperCase();
}
```

#### `Doctor`

**File:** `src/hospital/model/Doctor.java`

`Doctor` extends `Person` with `specialization` and `roomNumber`.

| Method | Purpose |
|---|---|
| `Doctor(int, String, int, String, String, String)` | Initializes shared person data and validates specialization and room. |
| `getSpecialization()` / `setSpecialization(String)` | Reads or validates and stores a nonblank, trimmed specialization. |
| `getRoomNumber()` / `setRoomNumber(String)` | Reads or validates and stores a nonblank, trimmed room value. |
| `getRole()` | Returns `"DOCTOR"`. |
| `summary()` | Adds specialization and room to the shared person summary. |

Getters provide read access to fields; setters centralize validation so invalid values cannot be assigned through those methods.

### Exceptions

#### `DuplicateRecordException`

**File:** `src/hospital/exceptions/DuplicateRecordException.java`

Extends `RuntimeException`. Its constructor accepts a message and passes it to the parent. `InMemoryRepository.save` uses it when an ID is already in use.

```java
// File: src/hospital/exceptions/DuplicateRecordException.java
public DuplicateRecordException(String message) {
    super(message);
}
```

#### `RecordNotFoundException`

**File:** `src/hospital/exceptions/RecordNotFoundException.java`

Also extends `RuntimeException` and passes a message to the parent. Search, update, and delete use it when the requested record does not exist.

```java
// File: src/hospital/exceptions/RecordNotFoundException.java
public RecordNotFoundException(String message) {
    super(message);
}
```

## Validation and errors

- **Whole-number input:** `readInt` repeats the prompt after non-numeric input.
- **Text input:** `readText` trims whitespace and rejects blank values.
- **Name, ailment, specialization, room:** setters reject `null` or blank text and trim accepted values.
- **Age:** must be from 0 to 120 inclusive.
- **Phone:** must contain exactly 10 digits; spaces, punctuation, and country codes are not accepted.
- **Blood group:** must be A+, A-, B+, B-, AB+, AB-, O+, or O- (input is case-insensitive); stored in uppercase.
- **Duplicate IDs:** a save fails with `DuplicateRecordException`.
- **Missing records:** search, update, or delete fails with `RecordNotFoundException`.
- **Update ID mismatch:** the repository rejects a replacement entity whose ID differs from the requested ID.
- **Menu errors:** runtime errors raised while handling menu actions are printed by `ConsoleView`; the menu loop can continue.

The ID is not validated as positive, and the application does not currently enforce uniqueness for phone numbers, names, doctor rooms, or other fields.

## Current limitations

- Data is held only in `LinkedHashMap` instances in memory. All patient and doctor records are lost when the application exits.
- There is no database, file persistence, authentication, web interface, appointment workflow, billing, or staff role management.
- Updating an entity replaces all of its fields; it is not a partial-field update.
- There is no automated test suite or build-tool configuration in the current project.
- `.vscode/settings.json` sets `src` as the Java source path for the VS Code Java extension.
