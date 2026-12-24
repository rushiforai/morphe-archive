// SPDX-License-Identifier: AGPL-3.0-or-later
package app.reseam.runtime;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Marks what patches call or fill in. Reseam's build generates a binding for each; its own annotation of this name
 * stands in for this one there. Morphe compiles the facades against this one, ships it nowhere and reads it nowhere.
 */
@Retention(RetentionPolicy.SOURCE)
public @interface Export {}
