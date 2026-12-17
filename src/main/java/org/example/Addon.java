package org.example;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
public @interface Addon {

    /**
     * @return The unifying url of the add-on in the Directory, or a full
     * https URL for add-ons not yet published in the Directory
     */
    String value();

}
