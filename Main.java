import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main (String[] args) throws InterruptedException {
        File[] fileHa = new File ("assets").listFiles();
        ArrayList<File> fileHayMatni = new ArrayList<>();
        if (fileHa == null) {
            System.out.println("Pooshe assets peyda nashod .");
            return;
        }
        for (File file : fileHa) {
            if (file.isFile() && file.getName().endsWith(".txt")) {
                fileHayMatni.add(file);
            }
        }
        if (fileHayMatni.size() != 20) {
            System.out.println("Bayad 20 file matni dar assets bashad .");
            return;
        }
        Natije natije = new Natije();

        if (args.length > 0 && args[0].equals("executor")) {
            ejraBaExecutorService(fileHayMatni , natije);
        }
        else {
            ejraBaThread(fileHayMatni , natije);
        }
        natije.chapNatije();
    }

    private static void ejraBaThread (ArrayList<File> fileHa , Natije natije)
            throws InterruptedException {
        Thread[] rismanHa = new Thread[fileHa.size()];
        for (int i = 0 ; i < fileHa.size() ; i++) {
            rismanHa[i] = new Thread (new FileKhan (fileHa.get(i) , natije));
            rismanHa[i].start();
        }
        for (Thread risman : rismanHa) {
            risman.join();
        }
    }

    private static void ejraBaExecutorService (ArrayList<File> fileHa , Natije natije)
            throws InterruptedException {
        ExecutorService executorService = Executors.newFixedThreadPool(fileHa.size());
        for (File file : fileHa) {
            executorService.execute (new FileKhan (file , natije));
        }
        executorService.shutdown();
        while (!executorService.awaitTermination (1 , TimeUnit.SECONDS)) {
            // Entezar ta payan kar hame risman ha
        }
    }
}




class FileKhan implements Runnable {
    private File file;
    private Natije natije;


    public FileKhan (File file , Natije natije) {
        this.file = file;
        this.natije = natije;
    }


    @Override
    public void run () {
        try (BufferedReader khanande = new BufferedReader (new FileReader(file))) {
            String kalame;
            while ((kalame = khanande.readLine()) != null) {
                kalame = kalame.trim();
                if (!kalame.isEmpty()) {
                    natije.sabtKalame(kalame);
                }
            }
        }
        catch (IOException khata) {
            natije.sabtKhata(file.getName());
        }
    }
}




class Natije {
    private HashSet<String> kalamatBedoonTekrar = new HashSet<>();
    private long tedadKalamat = 0;
    private long majmooTool = 0;
    private String bolandtarin = "";
    private String kootahTarin = "";
    private boolean khataDarKhandan = false;


    public synchronized void sabtKalame (String kalame) {
        kalamatBedoonTekrar.add(kalame);
        tedadKalamat++;
        majmooTool += kalame.length();
        if (kalame.length() > bolandtarin.length()
                || (kalame.length() == bolandtarin.length()
                && kalame.compareTo(bolandtarin) < 0)) {
            bolandtarin = kalame;
        }
        if (kootahTarin.isEmpty() || kalame.length() < kootahTarin.length()
                || (kalame.length() == kootahTarin.length()
                && kalame.compareTo(kootahTarin) < 0)) {
            kootahTarin = kalame;
        }
    }


    public synchronized void sabtKhata (String namFile) {
        khataDarKhandan = true;
        System.out.println("Khata dar khandan file : " + namFile); }


    public synchronized void chapNatije () {
        if (khataDarKhandan) {
            System.out.println("Natije kamel nist .");
            return;
        }
        double miangin = 0;
        if (tedadKalamat > 0) {
            miangin = (double) majmooTool / tedadKalamat; }
        System.out.println("****************************************");
        System.out.println("Tahlil kalamat -> AP-Kargah 9");
        System.out.println("----------------------------------------");
        System.out.println("1 ) Tedad kalamat bedoon tekrar : " + kalamatBedoonTekrar.size());
        System.out.println("2 ) Bolandtarin kalame : " + bolandtarin + " | Tool : " + bolandtarin.length());
        System.out.println("3 ) Kootah tarin kalame : " + kootahTarin + " | Tool : " + kootahTarin.length());
        System.out.printf("4 ) Miangin tool kalamat : %.2f%n", miangin);
        System.out.println("----------------------------------------");
        System.out.println("Finish !");
    }
}