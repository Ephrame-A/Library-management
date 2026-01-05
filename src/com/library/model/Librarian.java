package com.library.model;

import com.library.ui.LibrarianDashboard;

public class Librarian extends User {

    public Librarian(int id, String name, String email, String password) {
        super(id, name, email, password, "LIBRARIAN");
    }

    @Override
    public void showDashboard() {
        // Open the Librarian specific dashboard
        LibrarianDashboard dashboard = new LibrarianDashboard(this);
        dashboard.setVisible(true);
    }
}
