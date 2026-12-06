package tests;

import models.clubs.ClubModel;
import models.clubs.ClubsListResponseModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Список клубов")
public class ClubsTests extends TestBase {

    @Test
    @DisplayName("GET /clubs/: возвращает корректную структуру ответа")
    public void getClubsReturns200AndValidStructure() {
        ClubsListResponseModel response =
                step("Запрос списка клубов", () ->
                        api.clubs.getClubs());

        step("Проверка структуры ответа", () -> {
            assertThat(response).isNotNull();
            assertThat(response.count()).isGreaterThanOrEqualTo(0);
            assertThat(response.results()).isNotNull();
            // ответ пагинирован: results — только текущая страница, count — все клубы в базе
            assertThat(response.results()).hasSizeLessThanOrEqualTo(response.count());
        });
    }

    @Test
    @DisplayName("GET /clubs/: count не меньше размера текущей страницы")
    public void getClubsCountAtLeastResultsSize() {
        ClubsListResponseModel response =
                step("Запрос списка клубов", () ->
                        api.clubs.getClubs());

        step("Проверка пагинации", () ->
                assertThat(response.count())
                        .as("count должен покрывать размер текущей страницы")
                        .isGreaterThanOrEqualTo(response.results().size()));
    }

    @Test
    @DisplayName("GET /clubs/: каждый клуб содержит обязательные поля")
    public void getClubsEachClubHasRequiredFields() {
        ClubsListResponseModel response =
                step("Запрос списка клубов", () ->
                        api.clubs.getClubs());

        step("Проверка обязательных полей каждого клуба", () -> {
            for (ClubModel club : response.results()) {
                assertThat(club.id()).isNotNull().isPositive();
                assertThat(club.bookTitle()).isNotNull();
                assertThat(club.bookAuthors()).isNotNull();
                assertThat(club.publicationYear()).isNotNull();
                assertThat(club.description()).isNotNull();
                assertThat(club.telegramChatLink()).isNotNull();
                assertThat(club.owner()).isNotNull().isPositive();
                assertThat(club.members()).isNotNull();
                assertThat(club.reviews()).isNotNull();
                assertThat(club.created()).isNotNull();
            }
        });
    }

    @Test
    @DisplayName("GET /clubs/: присутствуют поля пагинации")
    public void getClubsPaginationFieldsPresent() {
        ClubsListResponseModel response =
                step("Запрос списка клубов", () ->
                        api.clubs.getClubs());

        step("Проверка наличия полей пагинации", () -> {
            assertThat(response.count()).isNotNull();
            // next и previous могут быть null при одной странице
            assertThat(response.results()).isNotNull();
        });
    }
}
