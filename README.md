# To-Do List

A command-line to-do list in Java with accounts, lists and tasks. It was built for the
individual practical midterm of the Software Design Principles course at Amirkabir
University of Technology. Names and titles can be typed in any
language, Persian included.

**Amirmahdi Abootorabian — 40313001**

The full report, with every diagram and design decision, is [docs/REPORT.pdf](docs/REPORT.pdf).

## Run it

You need Java 17 or later and Maven.

```sh
git clone https://github.com/RohamAbootorabian/todo-list.git
cd todo-list
mvn package
java -jar target/todo-list.jar
```

Type the number of a menu entry; 0 ends the program. Data is kept in memory, so it is gone
when the program ends. The program has three screens:

| Screen | Options |
|---|---|
| Welcome | Register, log in |
| Your lists (after login) | View, create, delete or open a list |
| Tasks of a list (after opening it) | View, add, edit, change status, delete, back to lists |

Lists and tasks are numbered from 1 for every user. Both screens after login also have *All unfinished tasks*, *Overdue tasks* and *Log out*.

To start with sample data, including overdue tasks, add `--demo` and log in as `demo` with
the password `demo1234`:

```sh
java -jar target/todo-list.jar --demo
```

## Check it

```sh
mvn test                          # all tests
sh tools/compare_behaviour.sh     # before the redesign against after it
```

The second command plays 13 scripted sessions on the version before the redesign and on the
one after it (`v2-layered`), and compares the screens. The initial version is the tag
`v1-initial`; the script uses `v1-initial-en`, the same code with its texts in English. The
three screens came after the redesign and are checked by `mvn test`. The script needs the
full Git history, which a normal clone has.

## Structure

```
src/main/java/ir/aut/todo
├── Main.java            start-up: connects the parts
├── DemoData.java        sample data for --demo
├── cli                  screens, questions and answers
├── service              the user stories and who may do what
├── repository           interfaces for data access, with their contracts
│   └── memory           in-memory implementations
├── security             password hashing
└── model                entities, value objects and their rules
src/test
├── java                 tests
└── resources/scenarios  scripted sessions (.in) and their screens (.expected)
docs
├── REPORT.pdf           the report, built from REPORT.md
├── REQUIREMENTS.md      every requirement and where it is checked
├── domain-stories       .egn sources (open at egon.io) and pictures
└── diagrams             PlantUML sources (.puml) and pictures
tools                    scripts for the comparison, the stories and the report
```

`cli` uses `service`, `service` uses the interfaces in `repository`, and all of them use
`model`. Only `Main` knows the classes in `memory` and `security`. `ArchitectureTest`
checks these rules.

## Rebuild the documents

These need Google Chrome on macOS, Python 3, Node.js and PlantUML.

```sh
python3 tools/domain_stories/build.py     # domain stories
plantuml -tpng docs/diagrams/*.puml       # UML diagrams
python3 tools/build_report.py             # the PDF report
```
