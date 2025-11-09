package ru.netology.data;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.configureFor;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

public class MyWiremockAPI {
    public void startWireMock() {
        WireMockServer wireMockServer = new WireMockServer(wireMockConfig().dynamicPort()); // Запуск сервера на случайном порте
        wireMockServer.start();
        configureFor("localhost", wireMockServer.port()); // Конфигурируем RestAssured для использования WireMock
    }

    public void stopWireMock() {
        WireMock.reset(); // Очищаем все настройки WireMock
        WireMock.shutdownServer(); // Останавливаем WireMock сервер
    }
}
