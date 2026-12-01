# What was simplified in the Java backend (second round)

Same packages, same class names, same public methods, same API answers, same data file.
Only the code inside the classes became shorter and simpler. The backend went from 1977 to 1388 lines
(not counting SelfTest, which was not changed).

| Before | Now |
|---|---|
| `{ ... }` on 3 lines for every short `if` | Short `if (...) { return x; }` on one line |
| Getters and setters spread over many lines | One-line getters; setters keep their validation |
| Overloaded constructors in Quiz, Test, Examination, Laboratory | One constructor each (overloading is still shown in `Course`: 2 constructors and 2 `addAssessment` methods) |
| Unused methods and constants (`toString`, `optionalNumber`, `ITEMS_AS_ADDED`) | Removed |
| `Stats` and `TargetResult` with long constructors | Plain classes with public fields, filled by `GradeCalculator` |
| Every JSON answer built with many `put` lines | One small helper `map("key", value, ...)` in `GradeService` |
| FileManager: `BufferedWriter`, `BufferedReader`, `try / finally` | `Files.write` and `Files.readAllBytes` (same file format) |
| Validator: two small helpers with extra checks | `requireNumber`, `asText`, `numberOrNaN` only |
| ApiServer: separate `routeCourses` method, helper `is(...)` | One `route` method with simple `if` lines; `send` closes the answer |
| Main: `GraphicsEnvironment` check before opening the browser | `try / catch` around `Desktop.browse` |

Still in the code (needed by the project sheet): classes and objects, constructors, `this`, access modifiers,
encapsulation, inheritance, polymorphism, abstraction (`Assessment`), method overloading, static members,
ArrayList / LinkedHashMap / HashMap, search, bubble sort, try-catch-finally-throw-throws, own exceptions, file handling.

How it was checked: SelfTest passes 45/45; 153 API requests (valid, invalid, file and path tests) gave identical
answers from the previous backend and this one; the data file written was byte-for-byte identical; loading a
damaged data file gave identical results.
