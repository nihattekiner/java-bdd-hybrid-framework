/**
 * <b>Hooks: code that runs automatically before and after every scenario.</b>
 *
 * <p>{@code UiHooks} opens a browser before each {@code @ui} scenario and closes it afterwards, taking a
 * screenshot first if the scenario failed. {@code ApiHooks} attaches the recorded HTTP requests and responses
 * to the report when an {@code @api} scenario fails. Scenarios never have to remember to do this themselves.
 *
 * <p>A detailed, method-by-method guide is in the {@code README.md} file of this folder.
 */
package io.github.nihattekiner.framework.hooks;
