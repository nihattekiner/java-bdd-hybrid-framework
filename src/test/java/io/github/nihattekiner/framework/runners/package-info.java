/**
 * <b>Runners: the "start button" of the test suite.</b>
 *
 * <p>When you type {@code mvn test}, Maven looks for a test class to run. This folder holds the only one,
 * {@code TestRunner}. It tells Cucumber where the feature files and step definitions are, which tags to run
 * (by default everything except {@code @known-bug}), which reports to write, and that scenarios may run in
 * parallel. You normally never edit it: you choose what to run from the command line instead.
 *
 * <p>A detailed, method-by-method guide is in the {@code README.md} file of this folder.
 */
package io.github.nihattekiner.framework.runners;
