package models.updateuser;

// PATCH /users/me/ — обновляем только одно поле
public record UpdateUserFirstNameBodyModel(String firstName) {}
