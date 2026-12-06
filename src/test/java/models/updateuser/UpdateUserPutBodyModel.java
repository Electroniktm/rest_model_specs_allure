package models.updateuser;

// PUT /users/me/ — полная замена профиля: username тоже обязателен
public record UpdateUserPutBodyModel(String username, String firstName, String lastName, String email) {}
