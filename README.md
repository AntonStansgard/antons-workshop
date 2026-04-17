# Antons Workshop

En webbaserad applikation för bokning och hantering av resurser i en verkstadsmiljö. Projektet är utvecklat som ett examensarbete med fokus på säkerhet, struktur och funktionalitet.

## Funktioner

- Användarhantering (registrering & inloggning)
- Rollbaserad åtkomst (admin/användare)
- Bokningssystem för utrustning
- Köhantering (waitlist)
- Certifieringssystem för användare
- Schemalagda processer för att hantera utgångna bokningar
- Administrationsfunktioner för hantering av användare, utrustning och certifikat

## Arkitektur

Applikationen är byggd enligt MVC-mönstret:

- **Controller** – Hanterar inkommande requests
- **Service** – Innehåller affärslogik
- **Repository** – Kommunikation med databasen (JPA)
- **Model** – Representerar data

## Teknologier

- Java 21
- Spring Boot
- Spring MVC
- Spring Security
- Spring Data JPA (Hibernate)
- Thymeleaf
- MySQL
- Maven
- Tomcat (embedded)

## Säkerhet

Applikationen använder Spring Security för:

- Autentisering (inloggning)
- Auktorisering (roller)
- Skydd av endpoints

## Databas

Projektet använder MySQL.

## Starta projektet

1. Klona projektet
2. Starta MySQL

Se till att din databas körs lokalt.

3.Kör applikationen

4. Öppna i webbläsare
   http://localhost:8080

## Funktionella delar
- Bokningar hanteras via BookingController
- Köhantering via WaitlistController
- Certifikat via CertificateController
- Schemaläggning via BookingScheduler och WaitlistScheduler
