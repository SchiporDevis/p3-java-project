# Titlu proiect
Money Manager

### Student
Schipor Devis

## Descriere
Aplicatia va ajuta utilizatorul sa isi gestioneze bugetul personal, sa isi urmareasca veniturile si cheltuielile, sa obtina o imagine clara asupra situatiei financiare.

## Obiective
Generale:
- Implementarea unei interfete grafice folosind JavaFX sau Swing
- Gestionarea datelor intr-o baza de date relationala
- Impartirea codului in pachete, metode - clean code
- Documentarea codului folosind JavaDoc
- Testarea automata a proiectului prin scrierea de teste unitare

Obiective referitoare la functionalitati:
- Implementarea unui sistem de filtrare, sortare și raportare a datelor financiare.
- Realizarea unei analize financiare automate (calcule, indicatori, sugestii)
- Integrarea unor grafice vizuale pentru o prezentare intuitivă a veniturilor și cheltuielilor
- (Optional) Implementarea autentificarii si salvarii datelor per utilizator

Obiectiv final: o aplicatie complet functionala, cu interfata grafica, capabila sa stocheze si sa analizeze date financiare reale intr-o baza de date SQL 

## Arhitectura (draft - va fi completata ulterior)
Clase principale:
- Cont: gestioneaza informatiile despre conturi financiare
- Tranzactie: reprezinta o operatie de venit/cheltuiala
- Categorie: clasifica tranzactiile pe tipuri
- Utilizator: gestioneaza datele personale (in cazul mai multor utilizatori) si preferintele
- RaportFinanciar: genereaza statistici si grafice
- Buget: stabileste limite per categorie/cont
- DatabaseManager: gestioneaza conexiunea si operatiile cu baza de date

## Functionalitati/Exemple utilizare
 Utilizatorul va putea sa: 
- gestioneze unul sau mai multe conturi
- gestioneze tranzactii de tip venit sau cheltuiala, pe mai multe categorii personalizabile
- gestioneze categorii de venit / cheltuieli ("Mancare", "Haine", "Transport", "Salariu")
- filtreze/sorteze tranzactiile dupa tip/categorie/perioada/interval etc
- vizualizeze cheltuielile si veniturile sub forma de grafice pentru o analiza mai buna a situatiei financiare
- vizualizeze indicatori financiari automati precum: economii lunare/ media cheltuielilor/ atentionari (ex: "Luna aceasta cheltuielile pentru iesiri in oras au crescut cu 25% fata de luna trecuta").

### Resurse (se va completa ulterior)

