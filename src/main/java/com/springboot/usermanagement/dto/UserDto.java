package com.springboot.usermanagement.dto;

public record UserDto(Long id ,
                      String firstName,
                      String lastName,
                      String email ) {
   /* here as we define record which means we
     have to pass the felds as parameter to this user dto
    main purpose of this to reduce boilerplate
    code such as generating constructors , equals(), hashCode(),
    and to String() methods, significantly reducing the need for boilerplate code */

}
