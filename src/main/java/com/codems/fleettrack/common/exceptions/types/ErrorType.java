package com.codems.fleettrack.common.exceptions.types;

import org.springframework.http.HttpStatus;

public interface ErrorType {

    String code();

    String message();

    HttpStatus status();
}
