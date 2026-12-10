/**
 * <b>Services: one class per API resource, one method per HTTP call.</b>
 *
 * <p>{@code HealthService} calls {@code /ping}, {@code AuthService} calls {@code /auth} and {@code BookingService}
 * calls {@code /booking}. Step definitions call these methods instead of building HTTP requests themselves.
 *
 * <p>A detailed, method-by-method guide is in the {@code README.md} file of this folder.
 */
package io.github.nihattekiner.framework.api.services;
