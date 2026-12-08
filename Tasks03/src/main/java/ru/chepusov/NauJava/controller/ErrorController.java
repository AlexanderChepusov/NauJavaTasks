package ru.chepusov.NauJava.controller;

import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

/*
@ControllerAdvice
public class ExceptionControllerAdvice
{
   @ExceptionHandler(java.lang.Exception.class)
   @ResponseBody
   @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
   public Exception exception(java.lang.Exception e)
   {
       return Exception.create(e);
   }

   @ExceptionHandler(ResourceNotFoundException.class)
   @ResponseBody
   @ResponseStatus(HttpStatus.NOT_FOUND)
   public Exception exception(ResourceNotFoundException e)
   {
       return Exception.create(e);
   }
}
 */

/**
 * Контроллер обработки исключений.
 * <p>
 *     Контроллер обеспечивает удобный вывод сообщения об ошибке,
 *     без лишней информации от Spring и Thymeleaf.
 *     Позволяет настроить обработку разных исключений.
 *     Использует для работы класс {@code AppException}.
 * </p>
 */
@ControllerAdvice
public class ErrorController {
    @ExceptionHandler(java.lang.Exception.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public AppException exception(java.lang.Exception e) {
        return AppException.create(e);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public AppException exception(ResourceNotFoundException e) {
        return AppException.create(e);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    //@ResponseBody
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public String userNotFoundException(UsernameNotFoundException e) {
        String message = e.getMessage();
        return "registration";
    }



}
