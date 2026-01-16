package view;

import controller.UserController;
import controller.VinylController;
import controller.OrderController;
import model.Vinyl;

import javax.swing.*;
import java.awt.*;
import java.awt.event.AWTEventListener;
import java.awt.event.WindowEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.lang.reflect.Field;

/**
 * A small runtime binder that attaches action listeners to the generated
 * Swing forms so we don't modify generated init code. Keeps wiring in one place.
 */
public class ViewBinder {

    private static boolean started = false;

    public static void startBinder() {
        if (started) return;
        started = true;
        // Attach a global AWT listener to detect when loginpage/homepage windows
        // are opened so we can bind listeners without editing generated code.
        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
            @Override
            public void eventDispatched(AWTEvent event) {
                if (event instanceof WindowEvent) {
                    WindowEvent we = (WindowEvent) event;
                    if (we.getID() == WindowEvent.WINDOW_OPENED) {
                        Object src = we.getWindow();
                        attachBindingsIfPossible(src);
                    }
                }
            }
        }, AWTEvent.WINDOW_EVENT_MASK);
    }

    public static void attachBindingsIfPossible(Object frame) {
        if (frame == null) return;

        // Attach to loginpage: add register and clear behavior
        if (frame instanceof loginpage) {
            bindLogin((loginpage) frame);
        }

        // Attach to homepage: wire navigation and admin/user actions
        if (frame instanceof homepage) {
            bindHomepage((homepage) frame);
        }
    }

    private static void bindLogin(loginpage lp) {
        try {
            // jButton2 = Register, jButton3 = Clear, jButton1 = Login
            Field fReg = loginpage.class.getDeclaredField("jButton2");
            Field fClear = loginpage.class.getDeclaredField("jButton3");
            fReg.setAccessible(true);
            fClear.setAccessible(true);
            JButton reg = (JButton) fReg.get(lp);
            JButton clr = (JButton) fClear.get(lp);

            reg.addActionListener(e -> {
                homepage h = new homepage();
                try {
                    Field panelField = homepage.class.getDeclaredField("jPanel2");
                    panelField.setAccessible(true);
                    javax.swing.JPanel panel = (javax.swing.JPanel) panelField.get(h);
                    java.awt.CardLayout cl = (java.awt.CardLayout) panel.getLayout();
                    cl.show(panel, "card4");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                h.setVisible(true);
                lp.dispose();
            });

            clr.addActionListener(e -> {
                try {
                    Field fUser = loginpage.class.getDeclaredField("jTextField1");
                    Field fPass = loginpage.class.getDeclaredField("jPasswordField1");
                    fUser.setAccessible(true);
                    fPass.setAccessible(true);
                    ((JTextField) fUser.get(lp)).setText("");
                    ((JPasswordField) fPass.get(lp)).setText("");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private static void bindHomepage(homepage h) {
        try {
            // navigation buttons on left: jButton6 User, jButton7 Admin, jButton8 Register
            Field fb6 = homepage.class.getDeclaredField("jButton6");
            Field fb7 = homepage.class.getDeclaredField("jButton7");
            Field fb8 = homepage.class.getDeclaredField("jButton8");
            fb6.setAccessible(true); fb7.setAccessible(true); fb8.setAccessible(true);
            JButton bUser = (JButton) fb6.get(h);
            JButton bAdmin = (JButton) fb7.get(h);
            JButton bRegister = (JButton) fb8.get(h);

            bUser.addActionListener(e -> h.showUserOnly());
            bAdmin.addActionListener(e -> h.showAdminOnly());
            bRegister.addActionListener(e -> {
                try {
                    Field panelField = homepage.class.getDeclaredField("jPanel2");
                    panelField.setAccessible(true);
                    javax.swing.JPanel panel = (javax.swing.JPanel) panelField.get(h);
                    java.awt.CardLayout cl = (java.awt.CardLayout) panel.getLayout();
                    cl.show(panel, "card4");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            // Admin: Add, Update, Delete, Clear, Undo
            Field fAdd = homepage.class.getDeclaredField("jButton1");
            Field fUpdate = homepage.class.getDeclaredField("jButton2");
            Field fDelete = homepage.class.getDeclaredField("jButton4");
            Field fClear = homepage.class.getDeclaredField("jButton3");
            Field fUndo = homepage.class.getDeclaredField("jButton9");
            fAdd.setAccessible(true); fUpdate.setAccessible(true); fDelete.setAccessible(true); fClear.setAccessible(true); fUndo.setAccessible(true);
            JButton bAdd = (JButton) fAdd.get(h);
            JButton bUpdate = (JButton) fUpdate.get(h);
            JButton bDelete = (JButton) fDelete.get(h);
            JButton bClear = (JButton) fClear.get(h);
            JButton bUndo = (JButton) fUndo.get(h);

            controller.VinylController vc = controller.UserController.vinylController;

            bAdd.addActionListener(e -> {
                try {
                    Field f1 = homepage.class.getDeclaredField("jTextField1"); f1.setAccessible(true);
                    Field f2 = homepage.class.getDeclaredField("jTextField2"); f2.setAccessible(true);
                    Field f3 = homepage.class.getDeclaredField("jTextField3"); f3.setAccessible(true);
                    Field f4 = homepage.class.getDeclaredField("jTextField4"); f4.setAccessible(true);
                    Field f5 = homepage.class.getDeclaredField("jTextField5"); f5.setAccessible(true);
                    Field f6 = homepage.class.getDeclaredField("jTextField6"); f6.setAccessible(true);
                    Field f7 = homepage.class.getDeclaredField("jTextField7"); f7.setAccessible(true);
                    String id = ((JTextField) f1.get(h)).getText();
                    String title = ((JTextField) f2.get(h)).getText();
                    String artist = ((JTextField) f3.get(h)).getText();
                    String genre = ((JTextField) f4.get(h)).getText();
                    int stock = Integer.parseInt(((JTextField) f5.get(h)).getText());
                    double price = Double.parseDouble(((JTextField) f6.get(h)).getText());
                    int year = Integer.parseInt(((JTextField) f7.get(h)).getText());

                    // basic validation
                    if (id.isEmpty() || title.isEmpty()) {
                        JOptionPane.showMessageDialog(h, "ID and Title required");
                        return;
                    }
                    if (year < 1000 || year > 3000) {
                        JOptionPane.showMessageDialog(h, "Year must be reasonable");
                        return;
                    }
                    if (stock < 0) {
                        JOptionPane.showMessageDialog(h, "Stock cannot be negative");
                        return;
                    }

                    model.Vinyl v = new model.Vinyl(id, title, artist, genre, year, price, stock);
                    if (!vc.addVinyl(v)) {
                        JOptionPane.showMessageDialog(h, "Duplicate ID, cannot add");
                        return;
                    }
                    JOptionPane.showMessageDialog(h, "Added successfully");
                    refreshAdminTable(h);
                } catch (NumberFormatException nfe) {
                    JOptionPane.showMessageDialog(h, "Please enter valid numeric values for year, stock, price");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            bUpdate.addActionListener(e -> {
                try {
                    Field uf1 = homepage.class.getDeclaredField("jTextField1"); uf1.setAccessible(true);
                    Field uf2 = homepage.class.getDeclaredField("jTextField2"); uf2.setAccessible(true);
                    Field uf3 = homepage.class.getDeclaredField("jTextField3"); uf3.setAccessible(true);
                    Field uf4 = homepage.class.getDeclaredField("jTextField4"); uf4.setAccessible(true);
                    Field uf5 = homepage.class.getDeclaredField("jTextField5"); uf5.setAccessible(true);
                    Field uf6 = homepage.class.getDeclaredField("jTextField6"); uf6.setAccessible(true);
                    Field uf7 = homepage.class.getDeclaredField("jTextField7"); uf7.setAccessible(true);
                    String id = ((JTextField) uf1.get(h)).getText();
                    String title = ((JTextField) uf2.get(h)).getText();
                    String artist = ((JTextField) uf3.get(h)).getText();
                    String genre = ((JTextField) uf4.get(h)).getText();
                    int stock = Integer.parseInt(((JTextField) uf5.get(h)).getText());
                    double price = Double.parseDouble(((JTextField) uf6.get(h)).getText());
                    int year = Integer.parseInt(((JTextField) uf7.get(h)).getText());

                    Vinyl v = new Vinyl(id, title, artist, genre, year, price, stock);
                    if (!vc.updateVinyl(v)) {
                        JOptionPane.showMessageDialog(h, "Update failed: ID not found");
                        return;
                    }
                    JOptionPane.showMessageDialog(h, "Updated successfully");
                    refreshAdminTable(h);
                } catch (NumberFormatException nfe) {
                    JOptionPane.showMessageDialog(h, "Please enter valid numeric values for year, stock, price");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            bDelete.addActionListener(e -> {
                try {
                    Field df = homepage.class.getDeclaredField("jTextField1"); df.setAccessible(true);
                    String id = ((JTextField) df.get(h)).getText();
                    if (!vc.deleteVinyl(id)) {
                        JOptionPane.showMessageDialog(h, "Delete failed: ID not found");
                        return;
                    }
                    JOptionPane.showMessageDialog(h, "Deleted (can undo)");
                    refreshAdminTable(h);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            bClear.addActionListener(e -> {
                try {
                    for (int i = 1; i <= 7; i++) {
                        Field f = homepage.class.getDeclaredField("jTextField" + i);
                        f.setAccessible(true);
                        ((JTextField) f.get(h)).setText("");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            bUndo.addActionListener(e -> {
                vc.undoDelete();
                refreshAdminTable(h);
            });

            // user-side: search, sort, add-to-cart, remove, place order
            Field fSearch = homepage.class.getDeclaredField("jButton10");
            Field fSortPrice = homepage.class.getDeclaredField("jButton11");
            Field fSortYear = homepage.class.getDeclaredField("jButton12");
            Field fSortTitle = homepage.class.getDeclaredField("jButton13");
            Field fViewAll = homepage.class.getDeclaredField("jButton14");
            Field fAddToCart = homepage.class.getDeclaredField("jButton15");
            Field fRemoveLast = homepage.class.getDeclaredField("jButton16");
            Field fPlaceOrder = homepage.class.getDeclaredField("jButton17");
            Field fLogout = homepage.class.getDeclaredField("jButton19");
            fSearch.setAccessible(true); fSortPrice.setAccessible(true); fSortYear.setAccessible(true); fSortTitle.setAccessible(true); fViewAll.setAccessible(true);
            fAddToCart.setAccessible(true); fRemoveLast.setAccessible(true); fPlaceOrder.setAccessible(true); fLogout.setAccessible(true);
            JButton bSearch = (JButton) fSearch.get(h);
            JButton bSP = (JButton) fSortPrice.get(h);
            JButton bSY = (JButton) fSortYear.get(h);
            JButton bST = (JButton) fSortTitle.get(h);
            JButton bVA = (JButton) fViewAll.get(h);
            JButton bATC = (JButton) fAddToCart.get(h);
            JButton bRL = (JButton) fRemoveLast.get(h);
            JButton bPO = (JButton) fPlaceOrder.get(h);
            JButton bLO = (JButton) fLogout.get(h);

            controller.OrderController oc = controller.UserController.orderController;

            bSearch.addActionListener(e -> {
                try {
                    Field sf = homepage.class.getDeclaredField("jTextField8"); sf.setAccessible(true);
                    String q = ((JTextField) sf.get(h)).getText();
                    // linear search across multiple fields
                    java.util.List<model.Vinyl> results = new java.util.ArrayList<>();
                    for (model.Vinyl v : vc.vinylList) {
                        if (v.title.toLowerCase().contains(q.toLowerCase()) || v.artist.toLowerCase().contains(q.toLowerCase()) || String.valueOf(v.year).equals(q)) {
                            results.add(v);
                        }
                    }
                    // populate jTable3 with results
                    refreshUserTable(h, results);
                } catch (Exception ex) { ex.printStackTrace(); }
            });

            bSP.addActionListener(e -> { vc.insertionSortByPrice(); refreshUserTable(h, vc.vinylList); });
            bSY.addActionListener(e -> { vc.selectionSortByYear(); refreshUserTable(h, vc.vinylList); });
            bST.addActionListener(e -> { vc.mergeSortByTitle(); refreshUserTable(h, vc.vinylList); });
            bVA.addActionListener(e -> { refreshUserTable(h, vc.vinylList); });

            bATC.addActionListener(e -> {
                try {
                    Field atc1 = homepage.class.getDeclaredField("jTextField9"); atc1.setAccessible(true);
                    Field atc2 = homepage.class.getDeclaredField("jTextField11"); atc2.setAccessible(true);
                    String id = ((JTextField) atc1.get(h)).getText();
                    model.Vinyl v = vc.linearSearch(id);
                    if (v == null) { JOptionPane.showMessageDialog(h, "Vinyl not found"); return; }
                    int qty = Integer.parseInt(((JTextField) atc2.get(h)).getText());
                    for (int i = 0; i < qty; i++) oc.addToCart(v);
                    JOptionPane.showMessageDialog(h, "Added to cart");
                } catch (NumberFormatException nfe) { JOptionPane.showMessageDialog(h, "Enter numeric quantity"); }
                catch (Exception ex) { ex.printStackTrace(); }
            });

            bRL.addActionListener(e -> { oc.removeLast(); JOptionPane.showMessageDialog(h, "Removed last item from cart"); });
            bPO.addActionListener(e -> { oc.clearCart(); JOptionPane.showMessageDialog(h, "Order placed (simulated)"); });
            bLO.addActionListener(e -> { h.dispose(); new loginpage().setVisible(true); });

            // register panel: handle registration
            Field fRegUser = homepage.class.getDeclaredField("jButton18");
            Field fRegClear = homepage.class.getDeclaredField("jButton20");
            Field fRegBack = homepage.class.getDeclaredField("jButton21");
            fRegUser.setAccessible(true); fRegClear.setAccessible(true); fRegBack.setAccessible(true);
            JButton bRegUser = (JButton) fRegUser.get(h);
            JButton bRegClr = (JButton) fRegClear.get(h);
            JButton bRegBack = (JButton) fRegBack.get(h);

            bRegUser.addActionListener(e -> {
                try {
                    Field rfUser = homepage.class.getDeclaredField("jTextField13"); rfUser.setAccessible(true);
                    Field rfp1 = homepage.class.getDeclaredField("jPasswordField1"); rfp1.setAccessible(true);
                    Field rfp2 = homepage.class.getDeclaredField("jPasswordField2"); rfp2.setAccessible(true);
                    String user = ((JTextField) rfUser.get(h)).getText();
                    String p1 = new String(((JPasswordField) rfp1.get(h)).getPassword());
                    String p2 = new String(((JPasswordField) rfp2.get(h)).getPassword());
                    if (!p1.equals(p2)) { JOptionPane.showMessageDialog(h, "Passwords do not match"); return; }
                    if (user.isEmpty() || p1.isEmpty()) { JOptionPane.showMessageDialog(h, "Provide username and password"); return; }
                    UserController uc = new UserController();
                    if (!uc.register(user, p1)) { JOptionPane.showMessageDialog(h, "Username exists"); return; }
                    JOptionPane.showMessageDialog(h, "Registered. You can login now.");
                    h.showUserOnly();
                } catch (Exception ex) { ex.printStackTrace(); }
            });

            bRegClr.addActionListener(e -> {
                try {
                    Field clr1 = homepage.class.getDeclaredField("jTextField13"); clr1.setAccessible(true);
                    Field clr2 = homepage.class.getDeclaredField("jPasswordField1"); clr2.setAccessible(true);
                    Field clr3 = homepage.class.getDeclaredField("jPasswordField2"); clr3.setAccessible(true);
                    ((JTextField) clr1.get(h)).setText("");
                    ((JPasswordField) clr2.get(h)).setText("");
                    ((JPasswordField) clr3.get(h)).setText("");
                } catch (Exception ex) { ex.printStackTrace(); }
            });

            bRegBack.addActionListener(e -> h.showUserOnly());

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private static void refreshAdminTable(homepage h) {
        try {
            controller.VinylController vc = controller.UserController.vinylController;
            Field t1 = homepage.class.getDeclaredField("jTable1"); t1.setAccessible(true);
            javax.swing.JTable table = (javax.swing.JTable) t1.get(h);
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (model.Vinyl v : vc.vinylList) {
                model.addRow(new Object[]{v.id, v.title, v.artist, v.genre, v.stock, v.price, v.year});
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private static void refreshUserTable(homepage h, java.util.List<model.Vinyl> list) {
        try {
            Field t3 = homepage.class.getDeclaredField("jTable3"); t3.setAccessible(true);
            javax.swing.JTable table = (javax.swing.JTable) t3.get(h);
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (model.Vinyl v : list) {
                model.addRow(new Object[]{v.id, v.title, v.artist, v.genre, v.year, v.price, v.stock});
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }
}
