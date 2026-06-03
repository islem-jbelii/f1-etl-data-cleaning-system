@echo off
REM ═══════════════════════════════════════════════════════════
REM  Script de compilation et exécution — ExcelImportClass
REM  Prérequis : les JARs POI dans le dossier lib/
REM ═══════════════════════════════════════════════════════════

SET LIB=lib
SET CP=.;%LIB%\poi-ooxml-5.2.3.jar;%LIB%\poi-5.2.3.jar;%LIB%\poi-ooxml-lite-5.2.3.jar;%LIB%\xmlbeans-5.1.1.jar;%LIB%\commons-compress-1.21.jar;%LIB%\commons-collections4-4.4.jar;%LIB%\commons-math3-3.6.1.jar;%LIB%\commons-io-2.11.0.jar;%LIB%\log4j-api-2.19.0.jar;%LIB%\log4j-core-2.19.0.jar;%LIB%\SparseBitSet-1.2.jar

echo [1/3] Compilation de GenererFichierTest.java...
javac -encoding UTF-8 -cp "%CP%" GenererFichierTest.java
if %ERRORLEVEL% NEQ 0 ( echo ERREUR compilation GenererFichierTest & pause & exit /b )

echo [2/3] Génération de donnees_test_f1.xlsx...
java -cp "%CP%" GenererFichierTest
if %ERRORLEVEL% NEQ 0 ( echo ERREUR génération Excel & pause & exit /b )

echo [3/3] Compilation et exécution de ExcelImportClass...
javac -encoding UTF-8 -cp "%CP%" ExcelImportClass.java
if %ERRORLEVEL% NEQ 0 ( echo ERREUR compilation ExcelImportClass & pause & exit /b )

java -cp "%CP%" ExcelImportClass donnees_test_f1.xlsx

echo.
echo Terminé. Appuyez sur une touche pour fermer.
pause
