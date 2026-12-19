# Yearly calendar update

Sandhya has no internet access, so the few dates that people decide rather than compute ship inside the app.
Plan one release each year between July and December, once the next year's orders are out.

## What is computed and needs no update

Panchang, festivals and vrats, Ekadashi (Smarta and Bhagavat), shraddha days, moonrise and Sankashti, eclipses
(lunar and solar, with local times and sutak), Easter and Good Friday, Parsi Navroz. These work for any year.
The regression tests check them against published almanacs: run `./gradlew testDebugUnitTest`.

## What to update each year

1. **Central government holidays** in `app/src/main/java/com/sandhya/app/astro/OfficialHolidays.kt`.
   - DoP&T publishes the Delhi list (gazetted holidays, Annexure I) around July for the next year.
     Add it under `ListId.DELHI` for that year.
   - The Central Government Employees Welfare Coordination Committee, Mumbai, publishes the Maharashtra list a few
     months later. Add it under `ListId.MAHARASHTRA`.
   - Bump `VERSION` and cite the order (number and date) in the KDoc above `PUBLISHED`.
   - Until a year is listed, Sandhya projects it from its own dates and labels it "expected".
     `BundledCalendarTest.projectionAgainstPublished2027` shows how a projection compares with the published list;
     add a test like it for each new year and look into any difference.
2. **Islamic dates.** The published list's Id-ul-Fitr, Bakrid, Muharram and Id-e-Milad replace Sandhya's crescent
   estimate automatically once the list is in `OfficialHolidays`. Check the previous year's sighted dates against
   the estimate (`BundledCalendarTest.islamic`) and add them as cases.
3. **Maharashtra state holidays.** The state's General Administration Department list (usually early December) is
   not bundled yet. If it is added, give it its own `ListId` and label it as the state list.
4. **Spot-check a printed Marathi almanac** for the new year: Lakshmi Pujan, Sankashti days, Smarta/Bhagavat
   Ekadashi, Gauri, Pola, Vasu Baras, Tulsi Vivah. Add a regression case for every disagreement you settle.
5. Bump `versionCode`/`versionName`, build the bundle and upload to Play.

## Sources

- DoP&T holiday orders: dopt.gov.in (Office Memoranda, JCA section).
- Eclipse checks in the tests: NASA eclipse tables ("Eclipse Predictions by Fred Espenak, NASA's GSFC") and
  timeanddate.com. Sandhya computes eclipses itself; no NASA data ships in the app.
