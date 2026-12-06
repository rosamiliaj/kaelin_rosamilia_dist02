package main;

import java.util.Scanner;
import java.util.BitSet;
import java.nio.charset.StandardCharsets;
import com.google.common.hash.Hashing;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.HashSet;


public class BloomFilter {
    private final int m;
    private final int k;
    private final BitSet bitSet;

    public BloomFilter(int m, int k){
        this.m = m;
        this.k = k;
        this.bitSet = new BitSet(m);
    }

    public static void main(String[] args) throws IOException {

        Scanner scanner = new Scanner(System.in);


        System.out.print("Fehlerwahrscheinlichkeit (p): ");
        double p = scanner.nextDouble();

        if(!(p > 0 && p <1)) {
            System.out.println("Dies ist eine ungültige Eingabe!");
            scanner.close();
            return;
        }


        //Wörter einlesen
        HashSet<String> words = new HashSet<>(Files.readAllLines(Path.of("Projekt/resources/words.txt")));

        words.remove("");
        int n = words.size();


        //Filtergrösse und Anzahl Hashfunktionen berechnen
        int m = calculateM(n,p);
        int k = calculateK(m,n);


        BloomFilter bloomFilter = new BloomFilter(m, k); //Bloom-Filter erstellt

        for(String word : words) { // Alle Wörter einfügen
            bloomFilter.add(word);
        }

        System.out.println("Eingefügte Wörter: " + words.size());

        // Fehlerwahrscheinlichkeit bestimmen
        int numberOfTests = 1_000_000;
        int falsePositives =0;
        int tested = 0;

        for(int i = 0; tested < numberOfTests; i++){
            String testWord = "testword_" + i;

            if(words.contains(testWord)){
                continue;
            }

            if(bloomFilter.mightContain(testWord)){
                falsePositives++;

            }
            tested++;
        }

        double experimentalP = (double) falsePositives / tested;

        System.out.println("Anzahl Elemente (n) : " + n);
        System.out.println("Filtergrösse (m): " + m +" Bits");
        System.out.println("Anzahl Hashfunktionen (k): " + k);
        System.out.println("Anzahl Tests: " + tested);
        System.out.println("False Positives: " + falsePositives);
        System.out.println("Gewünschte Fehlerwahrscheinlichkeit " + p);
        System.out.println("Experimentelle Fehlerwahrscheinlichkeit: " + experimentalP);

        scanner.close();

    }

        // Benötigte Filtergrösse berechnen
    public static int calculateM(int n, double p) {
        double size = Math.ceil(-(n * Math.log(p)) / Math.pow(Math.log(2), 2));
        if (size > Integer.MAX_VALUE){
            throw new IllegalArgumentException("Filter ist zu gross");
        }
        return  (int) size;
    }

    private int hash(String word, int seed){
        int hashValue = Hashing.murmur3_128(seed)
            .hashString(word, StandardCharsets.UTF_8)
            .asInt();

        return Math.floorMod(hashValue, m);

    }
    
    //Benötige anzahl Hashfunktionen
    public static int calculateK(int m, int n){
        return Math.max(1, (int) Math.round(((double) m / n) * Math.log(2)));
        
    }

    // Wort wird dem Bloom-Filter eingefügt
    public void add(String word){
        for(int i = 0; i < k; i++){
            int index = hash(word, i);
            bitSet.set(index);
        }
    }

    public boolean mightContain(String word){
        for (int i = 0; i < k; i++) {
            int index = hash(word,i);
            if (!bitSet.get(index)){
                return false;
            }
        }
        return true;
    }
}


