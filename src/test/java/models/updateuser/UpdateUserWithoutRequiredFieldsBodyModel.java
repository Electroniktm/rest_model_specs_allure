package models.updateuser;

// PUT /users/me/ без обязательных полей firstName/lastName/email
public record UpdateUserWithoutRequiredFieldsBodyModel(String username) {}
