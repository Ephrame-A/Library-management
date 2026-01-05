package com.library.model;

import com.library.ui.MemberDashboard;

public class Member extends User {
    
    public Member(int id, String name, String email, String password) {
        super(id, name, email, password, "MEMBER");
    }

    @Override
    public void showDashboard() {
        // Open the Member specific dashboard
        MemberDashboard dashboard = new MemberDashboard(this);
        dashboard.setVisible(true);
    }
}
