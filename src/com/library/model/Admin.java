package com.library.model;

import com.library.ui.LibrarianDashboard;

public class Admin extends User {

    public Admin(int id, String name, String email, String password) {
        super(id, name, email, password, "ADMIN");
    }

    @Override
    public void showDashboard() {
        // Admin uses the same dashboard as Librarian, but with extra privileges
        LibrarianDashboard dashboard = new LibrarianDashboard(this);
        dashboard.setVisible(true);
    }
}
