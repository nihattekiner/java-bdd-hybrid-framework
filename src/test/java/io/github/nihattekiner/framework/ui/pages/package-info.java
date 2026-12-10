/**
 * <b>Pages: one Java class per web page (the Page Object Model).</b>
 *
 * <p>Each class knows where the buttons and fields of one page are and offers actions a person would do there,
 * such as {@code signIn(...)} or {@code addToCart(...)}. Tests call these methods instead of searching for
 * elements themselves, so when the website changes only one class needs updating. {@code BasePage} contains the
 * waiting and clicking helpers that every page uses.
 *
 * <p>A detailed, method-by-method guide is in the {@code README.md} file of this folder.
 */
package io.github.nihattekiner.framework.ui.pages;
