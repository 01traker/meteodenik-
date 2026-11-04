
# Lekce 06 – Oprávnění polohy

Aplikace MeteoDeník používá oprávnění ACCESS_COARSE_LOCATION
pro získání přibližné polohy uživatele.

## Přehled čtyř stavů

| Stav | Chování aplikace |
|---|---|
| Nevyžádáno | Zobrazí vysvětlení a tlačítko pro získání polohy. |
| Zamítnuto | Zobrazí informaci o zamítnutí a možnost požádat znovu. |
| Zamítnuto trvale | Nabídne otevření nastavení aplikace. |
| Povoleno | Zobrazí informaci o povolení a dostupné souřadnice. |

## Screenshoty

### 1. Oprávnění dosud nebylo vyžádáno

![Nevyžádáno](poloha-01-nevyzadano.png)

### 2. Oprávnění bylo zamítnuto

![Zamítnuto](poloha-02-zamitnuto.png)

### 3. Oprávnění bylo zamítnuto trvale

![Zamítnuto trvale](poloha-03-zamitnuto-natrvalo.png)

### 4. Oprávnění bylo povoleno

![Povoleno](poloha-04-povoleno.png)

## Získávání polohy

Aplikace používá Android LocationManager a metodu
getLastKnownLocation().

Primárně se používá NETWORK_PROVIDER.
Pokud poslední známá poloha není dostupná,
aplikace zkusí GPS_PROVIDER.

Pokud nejsou dostupné souřadnice ani z jednoho
poskytovatele, zobrazí uživateli informaci
o nedostupnosti polohy.

Případná SecurityException je ošetřena.




## Proč ACCESS_COARSE_LOCATION?

Používáme ACCESS_COARSE_LOCATION, protože MeteoDeník
potřebuje pouze přibližnou polohu uživatele, aby mohl
zobrazit počasí v jeho okolí.

ACCESS_FINE_LOCATION poskytuje přesnější polohu,
například pomocí GPS. Pro účely této aplikace není
taková přesnost nutná.

Přibližná poloha je pro zobrazení počasí dostačující
a zároveň aplikace nevyžaduje více soukromých údajů,
než skutečně potřebuje.
