package models.updateuser;

// PUT /users/me/ — все поля обязательны
public record UpdateUserBodyModel(String firstName, String lastName, String email) {}
