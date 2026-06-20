# Changes — Fixing the 27 errors in `BookRepository.java`

Date: 2026-06-20

The errors reported in `BookRepository.java` (and the same set in `CategoryRepository.java`)
had **three root causes**. This document lists every change and where it was made.

---

## Root causes

| # | Cause | Symptom in IDE |
|---|-------|----------------|
| 1 | Imports pointed at `com.xoslu.tech.bookmanagementjavafx.*` (copy-pasted from another project) | `Cannot resolve symbol 'xoslu'`, `Cannot resolve symbol 'JpaUtil'` |
| 2 | `Book` and `Category` entity classes did not exist | `Cannot resolve symbol 'Book'` (×many) |
| 3 | Language level set to Java 9 | `Text block literals are not supported at language level '9'`, `module ... does not read jakarta.persistence` |

---

## Changes by file

### 1. `pom.xml`
**Location:** `maven-compiler-plugin` configuration (≈ lines 66–68)

Changed the Java language level from 9 to 17.

```diff
                 <configuration>
-                    <source>9</source>
-                    <target>9</target>
+                    <release>17</release>
                 </configuration>
```

*Why:* text blocks require Java 15+, and jakarta.persistence / Hibernate 6.4 require Java 17+.

---

### 2. `src/main/java/isi/diti3/book_management_javafx/entities/Book.java`  *(new file)*

Created the `Book` JPA entity:
- `@Entity` mapped to table `books`
- Fields: `id` (auto-generated), `title`, `author`, `isbn`, `category`
- `@ManyToOne` relationship to `Category` via `category_id`
- Explicit constructors, getters, and setters

---

### 3. `src/main/java/isi/diti3/book_management_javafx/entities/Category.java`  *(new file)*

Created the `Category` JPA entity:
- `@Entity` mapped to table `categories`
- Fields: `id` (auto-generated), `name`, `state` (boolean, default `true`)
- Explicit constructors, getters, setters, and `toString()`

> Note: explicit accessors were written instead of Lombok `@Getter`/`@Setter`
> because Lombok 1.18.42 does not generate accessors under the installed JDK 25.

---

### 4. `src/main/java/isi/diti3/book_management_javafx/repositories/BookRepository.java`
**Location:** import block (lines 3–4)

```diff
-import com.xoslu.tech.bookmanagementjavafx.config.JpaUtil;
-import com.xoslu.tech.bookmanagementjavafx.entities.Book;
+import isi.diti3.book_management_javafx.config.JpaUtil;
+import isi.diti3.book_management_javafx.entities.Book;
```

---

### 5. `src/main/java/isi/diti3/book_management_javafx/repositories/CategoryRepository.java`
**Location:** import block (lines 3–4)

```diff
-import com.xoslu.tech.bookmanagementjavafx.config.JpaUtil;
-import com.xoslu.tech.bookmanagementjavafx.entities.Category;
+import isi.diti3.book_management_javafx.config.JpaUtil;
+import isi.diti3.book_management_javafx.entities.Category;
```

---

### 6. `src/main/resources/isi/diti3/book_management_javafx/META-INF/persistence.xml`
**Location:** `<class>` declarations (lines 11–12)

Fixed the wrong/typo'd entity class names.

```diff
-        <class>isi.diti3.entities.Category</class>
-        <class>isiditi3.entities.Book</class>
+        <class>isi.diti3.book_management_javafx.entities.Category</class>
+        <class>isi.diti3.book_management_javafx.entities.Book</class>
```

---

### 7. `src/main/java/module-info.java`
**Location:** `opens` / `exports` block

Opened the entities package for Hibernate's reflective access and exported it.

```diff
     opens isi.diti3.book_management_javafx to javafx.fxml;
+    opens isi.diti3.book_management_javafx.entities to org.hibernate.orm.core;
     exports isi.diti3.book_management_javafx;
+    exports isi.diti3.book_management_javafx.entities;
```

---

## Verification

```bash
./mvnw clean compile
```

Compiles successfully with `--release 17`.

---

## Follow-ups (not errors, but worth addressing)

1. **Lombok** — `requires static lombok` in `module-info.java` is now unused; remove it
   if you don't plan to use Lombok (it doesn't work under JDK 25 anyway).
2. **IntelliJ language level** — set *File → Project Structure → Project SDK / Language level*
   to 17 so the IDE matches the Maven build.
3. **Hard-coded DB password** — `persistence.xml` line 19 contains a plaintext password.
   Move it to an environment variable or an untracked config file before committing.
