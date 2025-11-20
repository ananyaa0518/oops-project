import java.io.*;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
import java.util.Locale;

abstract class Resource {
    protected int id;
    protected String name;
    protected boolean available;

    public Resource(int id, String name) {
        this.id = id;
        this.name = name;
        this.available = true;
    }

    public abstract void display();
    public abstract String saveToString();
    public abstract String getType();

    public int getId() { return id; }
    public String getName() { return name; }
    public boolean isAvailable() { return available; }
    public void setAvailability(boolean status) { this.available = status; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass().getSuperclass() != o.getClass().getSuperclass()) return false;
        Resource resource = (Resource) o;
        return id == resource.id;
    }
}

class Book extends Resource {
    private String author;

    public Book(int id, String name, String author) {
        super(id, name);
        this.author = author;
    }

    @Override
    public void display() {
        System.out.printf("Book | ID: %d | Title: %s | Author: %s | Status: %s\n",
                id, name, author, (available ? "Available" : "Not Available"));
    }

    @Override
    public String saveToString() {
        return String.format("Book|%d|%s|%s|%b", id, name, author, available);
    }

    @Override
    public String getType() { return "Book"; }

    public String getAuthor() { return author; }
}

class Laptop extends Resource {
    private String model;

    public Laptop(int id, String name, String model) {
        super(id, name);
        this.model = model;
    }

    @Override
    public void display() {
        System.out.printf("Laptop | ID: %d | Name: %s | Model: %s | Status: %s\n",
                id, name, model, (available ? "Available" : "Not Available"));
    }

    @Override
    public String saveToString() {
        return String.format("Laptop|%d|%s|%s|%b", id, name, model, available);
    }

    @Override
    public String getType() { return "Laptop"; }

    public String getModel() { return model; }
}

class ResourceManager {
    private List<Resource> resources;
    private static final String FILE_NAME = "resources.txt";

    public ResourceManager() {
        this.resources = new ArrayList<>();
    }

    public Resource findResource(int id) {
        for (Resource r : resources) {
            if (r.getId() == id) {
                return r;
            }
        }
        return null;
    }

    public void addResource(Resource res) {
        try {
            if (findResource(res.getId()) != null) {
                throw new IllegalArgumentException("A resource with this ID already exists. Please use a unique ID.");
            }

            resources.add(res);
            System.out.println("\nResource added successfully.");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    public void displayAll() {
        if (resources.isEmpty()) {
            System.out.println("\nNo resources available to display.");
            return;
        }

        System.out.println("\n------ List of All Resources ------");
        for (Resource r : resources) {
            r.display();
        }
        System.out.println("-----------------------------------");
    }

    public void saveToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Resource r : resources) {
                writer.println(r.saveToString());
            }
            System.out.println("\nAll data saved successfully to '" + FILE_NAME + "'.");
        } catch (IOException e) {
            System.err.println("Error saving file: " + e.getMessage());
        }
    }

    public void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            System.out.println("No saved data found. Starting with an empty database.");
            return;
        }

        try (Scanner fileScanner = new Scanner(file)) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split("\\|", -1);

                if (parts.length >= 5) {
                    try {
                        String type = parts[0];
                        int id = Integer.parseInt(parts[1]);
                        String name = parts[2];
                        String extra = parts[3];
                        boolean available = Boolean.parseBoolean(parts[4]);

                        Resource res = null;
                        if (type.equals("Book")) {
                            res = new Book(id, name, extra);
                        } else if (type.equals("Laptop")) {
                            res = new Laptop(id, name, extra);
                        }

                        if (res != null) {
                            res.setAvailability(available);
                            resources.add(res);
                        }
                    } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                        System.err.println("Skipping malformed line in file: " + line);
                    }
                }
            }
            System.out.println("Previous data loaded successfully.");
        } catch (IOException e) {
            System.err.println("Error loading file: " + e.getMessage());
        }
    }

    public void searchByName(String keyword) {
        boolean found = false;
        String key = keyword.toLowerCase(Locale.ROOT);

        System.out.println("\n------ Search Results for '" + keyword + "' ------");
        for (Resource r : resources) {
            if (r.getName().toLowerCase(Locale.ROOT).contains(key)) {
                r.display();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No resource found matching the keyword: " + keyword);
        }
        System.out.println("--------------------------------------------------");
    }

    public void filterByAvailability(boolean status) {
        boolean found = false;
        String statusText = status ? "Available" : "Unavailable";
        System.out.println("\n------ " + statusText + " Resources ------");

        for (Resource r : resources) {
            if (r.isAvailable() == status) {
                r.display();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No resources found with the selected availability status.");
        }
        System.out.println("-----------------------------------");
    }
}

public class ResourceManagementSystem {

    public static void main(String[] args) {
        ResourceManager manager = new ResourceManager();
        manager.loadFromFile();

        Scanner scanner = new Scanner(System.in);
        int choice = 0;

        do {
            displayMenu();

            try {
                if (!scanner.hasNextInt()) {
                    scanner.next();
                    throw new InputMismatchException("Invalid input. Please enter a number between 1 and 8.");
                }

                choice = scanner.nextInt();
                scanner.nextLine();

                if (choice == 1) {
                    System.out.print("\nEnter Book ID: ");
                    int id = scanner.nextInt();
                    scanner.nextLine();
                    System.out.print("Enter Book Title: ");
                    String title = scanner.nextLine();
                    System.out.print("Enter Author Name: ");
                    String author = scanner.nextLine();
                    manager.addResource(new Book(id, title, author));
                }
                else if (choice == 2) {
                    System.out.print("\nEnter Laptop ID: ");
                    int id = scanner.nextInt();
                    scanner.nextLine();
                    System.out.print("Enter Laptop Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter Laptop Model: ");
                    String model = scanner.nextLine();
                    manager.addResource(new Laptop(id, name, model));
                }
                else if (choice == 3) {
                    manager.displayAll();
                }
                else if (choice == 4) {
                    manager.saveToFile();
                }
                else if (choice == 5) {
                    System.out.print("\nEnter Resource ID to search: ");
                    int id = scanner.nextInt();
                    scanner.nextLine();
                    Resource res = manager.findResource(id);
                    if (res != null) {
                        res.display();
                    } else {
                        System.out.println("No resource found with ID " + id + ".");
                    }
                }
                else if (choice == 6) {
                    System.out.print("\nEnter keyword to search by name: ");
                    String name = scanner.nextLine();
                    manager.searchByName(name);
                }
                else if (choice == 7) {
                    System.out.println("\n1. Show Available Resources");
                    System.out.println("2. Show Unavailable Resources");
                    System.out.print("Choose option: ");
                    int opt = scanner.nextInt();
                    scanner.nextLine();
                    if (opt == 1 || opt == 2) {
                        manager.filterByAvailability(opt == 1);
                    } else {
                        throw new IllegalArgumentException("Invalid option for filtering. Please choose 1 or 2.");
                    }
                }
                else if (choice == 8) {
                    manager.saveToFile();
                    System.out.println("\nAll data saved. Exiting program. Goodbye!");
                }
                else {
                    throw new IllegalArgumentException("Invalid choice. Please select a valid option.");
                }

            } catch (InputMismatchException | IllegalArgumentException e) {
                System.err.println("\nError: " + e.getMessage());
            } catch (Exception e) {
                 System.err.println("\nAn unexpected error occurred: " + e.getMessage());
            }

        } while (choice != 8);

        scanner.close();
    }

    private static void displayMenu() {
        System.out.println("\n==============================================");
        System.out.println("         Resource Management System");
        System.out.println("==============================================");
        System.out.println("1. Add a new Book");
        System.out.println("2. Add a new Laptop");
        System.out.println("3. Display all Resources");
        System.out.println("4. Save all Data");
        System.out.println("5. Search Resource by ID");
        System.out.println("6. Search Resource by Name");
        System.out.println("7. Filter Resources by Availability");
        System.out.println("8. Exit the Program");
        System.out.println("----------------------------------------------");
        System.out.print("Enter your choice: ");
    }
}
