package after.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import after.repository.HotelRepository;

// [BLOATER] Large Class: persistence logic extracted from the write Runnable and Main's load block
public class DataPersistenceService implements Runnable {
    private static final String BACKUP_FILE = "backup";

    private final HotelRepository repository;

    public DataPersistenceService(HotelRepository repository) {
        this.repository = repository;
    }

    // Loads a persisted HotelRepository from disk; returns a fresh instance if no backup exists
    public static HotelRepository loadOrCreate() {
        File f = new File(BACKUP_FILE);
        if (!f.exists()) return new HotelRepository();
        try (FileInputStream fin = new FileInputStream(f);
             ObjectInputStream ois = new ObjectInputStream(fin)) {
            return (HotelRepository) ois.readObject();
        } catch (Exception e) {
            System.out.println("Could not load backup, starting fresh.");
            return new HotelRepository();
        }
    }

    @Override
    public void run() {
        try (FileOutputStream fout = new FileOutputStream(BACKUP_FILE);
             ObjectOutputStream oos = new ObjectOutputStream(fout)) {
            oos.writeObject(repository);
        } catch (Exception e) {
            System.out.println("Error saving backup: " + e);
        }
    }
}
