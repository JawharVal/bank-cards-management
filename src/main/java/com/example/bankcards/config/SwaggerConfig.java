package com.example.bankcards.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @io.swagger.v3.oas.annotations.info.Info(
                title = "Bank Cards Management API",
                version = "1.0.0",
                description = """
                        REST API для системы управления банковскими картами.
                        
                        Основные возможности:
                        - Регистрация и авторизация (JWT)
                        - Управление пользователями (ADMIN)
                        - Управление картами: создание, блокировка, активация, удаление
                        - Просмотр своих карт с пагинацией и фильтрацией по статусу
                        - Переводы между своими картами
                        """,
                contact = @Contact(
                        name = "Jawhar MAATOUK",
                        email = "jawhar.maatouk1@gmail.com"
                )
        ),
        servers = {
                @Server(
                        url = "http://localhost:8081",
                        description = "Local development"
                )
        }
)

public class SwaggerConfig {

}
