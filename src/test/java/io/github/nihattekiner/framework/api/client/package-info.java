/**
 * <b>Client: settings shared by every HTTP request.</b>
 *
 * <p>{@code SpecFactory} defines the base address, headers and timeouts once. {@code TokenManager} logs in to
 * the API and remembers the token. {@code AuthMode} says how a request authenticates. {@code ExchangeRecorderFilter}
 * and {@code ApiExchangeRecorder} quietly record every request and response so they can be shown only when a test
 * fails.
 *
 * <p>A detailed, method-by-method guide is in the {@code README.md} file of this folder.
 */
package io.github.nihattekiner.framework.api.client;
