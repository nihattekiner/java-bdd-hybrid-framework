/**
 * <b>Context: the shared "notebook" of one scenario.</b>
 *
 * <p>A scenario is made of several steps that live in different Java classes. When one step opens a page or
 * creates a booking, the next step needs to know about it. {@code UiContext} (browser pages) and
 * {@code ApiContext} (last HTTP response, created booking) are that notebook. PicoContainer creates a fresh
 * notebook for every scenario and hands the same one to every step class of that scenario, so parallel
 * scenarios never see each other's data.
 *
 * <p>A detailed, method-by-method guide is in the {@code README.md} file of this folder.
 */
package io.github.nihattekiner.framework.context;
