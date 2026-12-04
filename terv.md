# Java alkalmazások előadás beadandó terv (Spring Boot)

## Közös szabályok
- Repo: git@github.com:MiknaUr/JAVA-EA-BEADANDO.git (SSH), nyilvános
- Mindenki saját, azonosítható git névvel és email címmel commitol, commit signing nem szükséges
- Személyenként legalább 5 commit, minden feladat külön
- A .env fájl (Oanda token és account ID) és a temp mappa soha nem kerül fel (!)
- Az Oanda adatok a dokumentációba kerülnek
- Java 25, Spring Boot, Maven (kötelező)
- A beadando.jar a repo főmappájába kerül, a java -jar beadando.jar paranccsal kell futnia
- Dev1 a master branchen dolgozik, Dev2 saját branchen, ami a terv szerint lesz majd mergelve
- Közös fájlokat (pom.xml, application.properties, .env.example, layout, menü) csak Dev1 módosít, Dev2 saját controller és service osztályokban dolgozik, a conflictok elkerülése érdekében

## Előkészítés (Dev1, master branch)
- Commit 1: .gitignore (.env, temp, target), Spring Boot Maven projekt Java 25 alatt, pom.xml minden szükséges függőséggel (web, thymeleaf, web services, data jpa, h2, test), finalName: beadando
- Commit 2: application.properties a H2 adatbázissal, fájlba mentéssel a c:\data mappában
- Commit 3: .env.example a kulcsnevekkel, beolvasás a .env fájlból, közös Oanda kliens beállítás a Forex menükhöz
- Commit 4: Ingyenes reszponzív téma, közös Thymeleaf layout, menü váz minden menüponttal, lábléc a készítők nevével és Neptun kódjával
- Dev2 felvétele közreműködőnek (Settings, Collaborators)
- Dev2 klónozza a repót, létrehozza a dev2 branchet a master branchből, a saját .env fájlját a .env.example alapján

## Dev1 fele (master branch)
- Commit 5: SOAP kliens a Magyar Nemzeti Bank webszolgáltatásához a SOAP kliens készítés fejezet szerint
- Commit 6: SOAP menü, deviza legördülő listában, kezdő és befejező dátum date típusú mezőben, eredmény táblázatban
- Commit 7: SOAP árfolyamok grafikonja Chart.js használatával
- Commit 8: Forex-Account menü, számlainformációk kiírása
- Commit 9: Forex-Aktár menü, instrumentum legördülő listában, aktuális ár kiírása
- Commit 10: Teszt menü, űrlapos alkalmazás a 4 műveletes kalkulátor nehézségével
- Commit 11: JUnit és MockMvc tesztek a Teszt menühöz, a Java Tesztelés fejezet mennyiségében

## Dev2 fele (dev2 branch)
- Commit 1: Főoldal látványos bemutató tartalommal, képek és szövegek az internetről
- Commit 2: Forex-Histár menü, instrumentum és granularity legördülő listában, az utolsó 10 historikus ár kiírása
- Commit 3: Forex-Nyit menü, instrumentum legördülő listában, mennyiség numerikus mezőben (pozitív: Long, negatív: Short), pozíció nyitása piaci áron
- Commit 4: Forex-Poz menü, nyitott pozíciók táblázatban
- Commit 5: Forex-Zár menü, tradeId numerikus mezőben, pozíció zárása piaci áron
- Commit 6: Adatbázis kiválasztása a megadott forrásokból, JPA entitás és repository egy táblához, adatok betöltése a H2 adatbázisba
- Commit 7: REST végpontok a táblához (Create, Read, Update, Delete)
- Commit 8: React menü, React kliens Axios használatával, builddel (nem Babel/standalone), a build kimenete a static mappába kerül

## Pr
- Dev2 pull requestet nyit a dev2 branchből a masterbe
- Dev1 átnézi, feloldja az ütközéseket, majd mergeli
- A dev2 branch megmarad a merge után

## Utómunka
- Dev1: beadando.jar készítése a JAR készítése IntelliJ-ben fejezet szerint, másolás a repo főmappájába
- Dev1: A beadando.jar a .env tartalmával együtt készül, így önmagában letöltve is fut
- Dev2: Tesztelés a java -jar beadando.jar paranccsal Java 25 alatt, minden menüvel
- Mindketten: Hibajavítások külön commitokban, utána új beadando.jar

## Dokumentáció TODO
- Legalább 10 oldal képernyőképekkel
- Választott téma neve és forrása
- Minden pont megvalósításának leírása, ki melyik részt készítette
- A második oldalon GitHub URL, Oanda belépési adatok és a .env tartalma
- Képernyőképek a tesztek futtatásáról
- Fájlnév: Név-NeptunKód.pdf, mindkét fejlesztő külön beadja Teamsen
