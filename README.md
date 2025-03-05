# Java Postfix Calculator

Interactive console calculator for evaluating expressions in postfix notation (Reverse Polish notation).

## Features

- Addition, subtraction, multiplication and integer division
- Variables `x1`–`x5`
- Variable assignment
- Arbitrary-precision integers via `BigInteger`
- Basic validation and error handling
- Interactive REPL with `quit` command

## Examples

```text
> 3 2 -
1
> x1 = 2 3 +
5
> x1 10 *
50
> quit
```

## Run

Requires Java 21 or newer.

```bash
javac src/Main.java
java -cp src Main
```

## Project context

Homework assignment for an introductory Java programming course. The original task specification is available in `docs/assignment.pdf`.
