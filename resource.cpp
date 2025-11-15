#include <iostream>
#include <fstream>
#include <vector>
#include <string>
#include <stdexcept>
#include <algorithm>
using namespace std;

// ===================== Base Class =====================
class Resource {
protected:
    int id;
    string name;
    bool available;

public:
    Resource(int i = 0, string n = "") : id(i), name(n), available(true) {}

    virtual void display() const = 0;
    virtual void saveToFile(ofstream &fout) const = 0;
    virtual string getType() const = 0;

    int getId() const { return id; }
    string getName() const { return name; }
    bool isAvailable() const { return available; }
    void setAvailability(bool status) { available = status; }

    bool operator==(const Resource &r) const {
        return this->id == r.id;
    }

    virtual ~Resource() {}
};

// ===================== BOOK CLASS =====================
class Book : public Resource {
    string author;

public:
    Book(int i = 0, string n = "", string a = "")
        : Resource(i, n), author(a) {}

    void display() const override {
        cout << "Book | ID: " << id
             << " | Title: " << name
             << " | Author: " << author
             << " | Status: " << (available ? "Available" : "Not Available")
             << endl;
    }

    void saveToFile(ofstream &fout) const override {
        fout << "Book|" << id << "|" << name << "|" << author << "|" << available << "\n";
    }

    string getType() const override { return "Book"; }
};

// ===================== LAPTOP CLASS =====================
class Laptop : public Resource {
    string model;

public:
    Laptop(int i = 0, string n = "", string m = "")
        : Resource(i, n), model(m) {}

    void display() const override {
        cout << "Laptop | ID: " << id
             << " | Name: " << name
             << " | Model: " << model
             << " | Status: " << (available ? "Available" : "Not Available")
             << endl;
    }

    void saveToFile(ofstream &fout) const override {
        fout << "Laptop|" << id << "|" << name << "|" << model << "|" << available << "\n";
    }

    string getType() const override { return "Laptop"; }
};

// ================== RESOURCE MANAGER ==================
class ResourceManager {
    vector<Resource*> resources;

public:
    template <typename T>
    Resource* findResource(T key) {
        for (auto r : resources) {
            if (r->getId() == key)
                return r;
        }
        return nullptr;
    }

    void addResource(Resource* res) {
        try {
            if (findResource(res->getId()) != nullptr)
                throw runtime_error("A resource with this ID already exists. Please use a unique ID.");

            resources.push_back(res);
            cout << "\nResource added successfully.\n";
        }
        catch (exception &e) {
            cout << "Error: " << e.what() << endl;
            delete res;
        }
    }

    void displayAll() const {
        if (resources.empty()) {
            cout << "\nNo resources available to display.\n";
            return;
        }

        cout << "\n------ List of All Resources ------\n";
        for (auto r : resources)
            r->display();
        cout << "-----------------------------------\n";
    }

    void saveToFile() const {
        ofstream fout("resources.txt");
        for (auto r : resources)
            r->saveToFile(fout);
        fout.close();
        cout << "\nAll data saved successfully to 'resources.txt'.\n";
    }

    void loadFromFile() {
        ifstream fin("resources.txt");
        if (!fin) {
            cout << "No saved data found. Starting with an empty database.\n";
            return;
        }

        string line;
        while (getline(fin, line)) {
            string type, name, extra;
            int id, avail;

            auto parse = [&](string &src) {
                size_t pos = src.find('|');
                string token = src.substr(0, pos);
                src.erase(0, pos + 1);
                return token;
            };

            type = parse(line);
            id = stoi(parse(line));
            name = parse(line);
            extra = parse(line);
            avail = stoi(parse(line));

            Resource* res = nullptr;
            if (type == "Book")
                res = new Book(id, name, extra);
            else if (type == "Laptop")
                res = new Laptop(id, name, extra);

            if (res) {
                res->setAvailability(avail);
                resources.push_back(res);
            }
        }

        fin.close();
        cout << "Previous data loaded successfully.\n";
    }

    void searchByName(const string &keyword) const {
        bool found = false;
        string key = keyword;
        transform(key.begin(), key.end(), key.begin(), ::tolower);

        for (auto r : resources) {
            string resName = r->getName();
            transform(resName.begin(), resName.end(), resName.begin(), ::tolower);
            if (resName.find(key) != string::npos) {
                r->display();
                found = true;
            }
        }

        if (!found)
            cout << "\nNo resource found matching the keyword: " << keyword << endl;
    }

    void filterByAvailability(bool status) const {
        bool found = false;
        for (auto r : resources) {
            if (r->isAvailable() == status) {
                r->display();
                found = true;
            }
        }

        if (!found)
            cout << "\nNo resources found with the selected availability status.\n";
    }

    ~ResourceManager() {
        for (auto r : resources)
            delete r;
    }
};

// ======================= MAIN =======================
int main() {
    ResourceManager manager;
    manager.loadFromFile();

    int choice;

    do {
        cout << "\n==============================================\n";
        cout << "         Resource Management System\n";
        cout << "==============================================\n";
        cout << "1. Add a new Book\n";
        cout << "2. Add a new Laptop\n";
        cout << "3. Display all Resources\n";
        cout << "4. Save all Data\n";
        cout << "5. Search Resource by ID\n";
        cout << "6. Search Resource by Name\n";
        cout << "7. Filter Resources by Availability\n";
        cout << "8. Exit the Program\n";
        cout << "----------------------------------------------\n";
        cout << "Enter your choice: ";

        try {
            if (!(cin >> choice)) {
                cin.clear();
                cin.ignore(1000, '\n');
                throw runtime_error("Invalid input. Please enter a number between 1 and 8.");
            }

            if (choice == 1) {
                int id;
                string title, author;
                cout << "\nEnter Book ID: ";
                cin >> id;
                cin.ignore();
                cout << "Enter Book Title: ";
                getline(cin, title);
                cout << "Enter Author Name: ";
                getline(cin, author);
                manager.addResource(new Book(id, title, author));
            }
            else if (choice == 2) {
                int id;
                string name, model;
                cout << "\nEnter Laptop ID: ";
                cin >> id;
                cin.ignore();
                cout << "Enter Laptop Name: ";
                getline(cin, name);
                cout << "Enter Laptop Model: ";
                getline(cin, model);
                manager.addResource(new Laptop(id, name, model));
            }
            else if (choice == 3)
                manager.displayAll();
            else if (choice == 4)
                manager.saveToFile();
            else if (choice == 5) {
                int id;
                cout << "\nEnter Resource ID to search: ";
                cin >> id;
                Resource* res = manager.findResource(id);
                if (res)
                    res->display();
                else
                    cout << "No resource found with ID " << id << ".\n";
            }
            else if (choice == 6) {
                cin.ignore();
                string name;
                cout << "\nEnter keyword to search by name: ";
                getline(cin, name);
                manager.searchByName(name);
            }
            else if (choice == 7) {
                int opt;
                cout << "\n1. Show Available Resources\n";
                cout << "2. Show Unavailable Resources\n";
                cout << "Choose option: ";
                cin >> opt;
                manager.filterByAvailability(opt == 1);
            }
            else if (choice == 8) {
                manager.saveToFile();
                cout << "\nAll data saved. Exiting program. Goodbye!\n";
            }
            else {
                throw runtime_error("Invalid choice. Please select a valid option.");
            }
        }
        catch (exception &e) {
            cout << "\nError: " << e.what() << endl;
        }

    } while (choice != 8);

    return 0;
}