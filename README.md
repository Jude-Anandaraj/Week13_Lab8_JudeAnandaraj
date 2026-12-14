# Week13_Lab8_JudeAnandaraj

Week 13 Lab Work — JavaFX Lotto Number Generator

## Software versions

| Software | Version |
|---|---|
| JDK | 25 |
| JavaFX SDK | 25.0.5 |
| MySQL Connector/J | 9.7.0 |
| IDE | Eclipse |

## Database setup

1. In MySQL Workbench, run `database/lotto_db.sql`.
   It creates the `lotto_db` database and the `lotto_results` table.
2. In `src/lotto/database/DatabaseConnection.java`, change `DB_PASSWORD` to your MySQL password.
   Connection: `jdbc:mysql://localhost:3306/lotto_db`, user `root`.

## Eclipse setup

1. **File > Import > General > Existing Projects into Workspace** and select this folder.
2. **Project > Properties > Java Build Path > Libraries** (update the paths to match your computer):
   - **Modulepath:** the JAR files from the JavaFX SDK `lib` folder.
   - **Classpath:** the MySQL Connector/J JAR.
3. **Project > Clean**.
4. Right-click `src/lotto/application/Main.java` > **Run As > Java Application**.

Optional: to hide the Java "restricted method" warning at startup, add `--enable-native-access=javafx.graphics` to the VM arguments in **Run Configurations**.

## Project structure

```
src/
├── module-info.java
└── lotto/
    ├── application/   Main (JavaFX screen, background thread, five-run limit)
    ├── service/       LottoService (input checks, SecureRandom numbers)
    ├── model/         RunHistory (Hashtable of completed runs)
    ├── dao/           LottoDAO (saves a draw with PreparedStatement)
    └── database/      DatabaseConnection (JDBC connection)
database/              lotto_db.sql
```

## Testing checklist

| Input (min, max, quantity) | Expected result |
|---|---|
| 1, 42, 6 | Six sorted unique numbers saved and displayed |
| 0, 100, 101 | All 101 values, from 0 to 100 |
| 7, 7, 1 | Result is 7 |
| blank, 42, 6 | Whole-number validation message |
| abc, 42, 6 | Whole-number validation message |
| -1, 42, 6 | Range validation message |
| 1, 101, 6 | Range validation message |
| 42, 1, 6 | Minimum/maximum validation message |
| 1, 42, 0 | Quantity validation message |
| 1, 3, 4 | Not enough unique values |
| 1, 42, 1.5 | Whole-number validation message |
| Five successful draws, then click again | Sixth run prevented; no new row |
| MySQL stopped or password incorrect | Database error; run not counted |
| Restart application | Session history and count reset; saved rows remain |

Check the saved rows in Workbench with:

```sql
SELECT * FROM lotto_db.lotto_results ORDER BY run_id;
```
