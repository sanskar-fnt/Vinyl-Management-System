package controller;

import javax.swing.*;
import java.lang.reflect.Field;

/**
 * Implementation of binding logic (reflection) kept in controller package.
 */
public class ViewBinderImpl {

    public static void bindLogin(view.loginpage lp) {
        try {
            Field fReg = view.loginpage.class.getDeclaredField("jButton2");
            Field fClear = view.loginpage.class.getDeclaredField("jButton3");
            fReg.setAccessible(true);
            fClear.setAccessible(true);
            JButton reg = (JButton) fReg.get(lp);
            JButton clr = (JButton) fClear.get(lp);

            reg.addActionListener(e -> {
                view.homepage h = new view.homepage();
                try {
                    Field panelField = view.homepage.class.getDeclaredField("jPanel2");
                    panelField.setAccessible(true);
                    javax.swing.JPanel panel = (javax.swing.JPanel) panelField.get(h);
                    java.awt.CardLayout cl = (java.awt.CardLayout) panel.getLayout();
                    cl.show(panel, "card4");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                h.setVisible(true);
                // hide login window so it can be reused later
                lp.setVisible(false);
            });

            clr.addActionListener(e -> {
                try {
                    Field fUser = view.loginpage.class.getDeclaredField("jTextField1");
                    Field fPass = view.loginpage.class.getDeclaredField("jPasswordField1");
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

    public static void bindHomepage(view.homepage h) {
        try {
            Field fb6 = view.homepage.class.getDeclaredField("jButton6");
            Field fb7 = view.homepage.class.getDeclaredField("jButton7");
            Field fb8 = view.homepage.class.getDeclaredField("jButton8");
            fb6.setAccessible(true); fb7.setAccessible(true); fb8.setAccessible(true);
            JButton bUser = (JButton) fb6.get(h);
            JButton bAdmin = (JButton) fb7.get(h);
            JButton bRegister = (JButton) fb8.get(h);

            bUser.addActionListener(e -> {
                model.User cu = controller.UserController.currentUser;
                if (cu != null && "admin".equalsIgnoreCase(cu.role)) {
                    JOptionPane.showMessageDialog(h, "Admins cannot access the user dashboard");
                    return;
                }
                h.showUserOnly();
            });

            bAdmin.addActionListener(e -> {
                model.User cu = controller.UserController.currentUser;
                if (cu == null || !"admin".equalsIgnoreCase(cu.role)) {
                    JOptionPane.showMessageDialog(h, "Only admins can access the admin dashboard");
                    return;
                }
                h.showAdminOnly();
            });
            bRegister.addActionListener(e -> {
                try {
                    // Prevent admins from accessing registration
                    model.User cu = controller.UserController.currentUser;
                    if (cu != null && "admin".equalsIgnoreCase(cu.role)) {
                        JOptionPane.showMessageDialog(h, "Admins cannot access the registration panel");
                        return;
                    }

                    // find first JPanel with CardLayout in the frame
                    javax.swing.JPanel cardPanel = findCardPanel(h.getContentPane());
                    if (cardPanel != null) {
                        java.awt.CardLayout cl = (java.awt.CardLayout) cardPanel.getLayout();
                        cl.show(cardPanel, "card4");
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            });

            Field fAdd = view.homepage.class.getDeclaredField("jButton1");
            Field fUpdate = view.homepage.class.getDeclaredField("jButton2");
            Field fDelete = view.homepage.class.getDeclaredField("jButton4");
            Field fClear = view.homepage.class.getDeclaredField("jButton3");
            Field fUndo = view.homepage.class.getDeclaredField("jButton9");
            fAdd.setAccessible(true); fUpdate.setAccessible(true); fDelete.setAccessible(true); fClear.setAccessible(true); fUndo.setAccessible(true);
            JButton bAdd = (JButton) fAdd.get(h);
            JButton bUpdate = (JButton) fUpdate.get(h);
            JButton bDelete = (JButton) fDelete.get(h);
            JButton bClear = (JButton) fClear.get(h);
            JButton bUndo = (JButton) fUndo.get(h);

            controller.VinylController vc = controller.UserController.vinylController;

            bAdd.addActionListener(e -> {
                try {
                    Field f1 = view.homepage.class.getDeclaredField("jTextField1"); f1.setAccessible(true);
                    Field f2 = view.homepage.class.getDeclaredField("jTextField2"); f2.setAccessible(true);
                    Field f3 = view.homepage.class.getDeclaredField("jTextField3"); f3.setAccessible(true);
                    Field f4 = view.homepage.class.getDeclaredField("jTextField4"); f4.setAccessible(true);
                    Field f5 = view.homepage.class.getDeclaredField("jTextField5"); f5.setAccessible(true);
                    Field f6 = view.homepage.class.getDeclaredField("jTextField6"); f6.setAccessible(true);
                    Field f7 = view.homepage.class.getDeclaredField("jTextField7"); f7.setAccessible(true);
                    String id = ((JTextField) f1.get(h)).getText();
                    String title = ((JTextField) f2.get(h)).getText();
                    String artist = ((JTextField) f3.get(h)).getText();
                    String genre = ((JTextField) f4.get(h)).getText();
                    int stock = Integer.parseInt(((JTextField) f5.get(h)).getText());
                    double price = Double.parseDouble(((JTextField) f6.get(h)).getText());
                    int year = Integer.parseInt(((JTextField) f7.get(h)).getText());

                    if (id.isEmpty() || title.isEmpty()) { JOptionPane.showMessageDialog(h, "ID and Title required"); return; }
                    if (year < 1000 || year > 3000) { JOptionPane.showMessageDialog(h, "Year must be reasonable"); return; }
                    if (stock < 0) { JOptionPane.showMessageDialog(h, "Stock cannot be negative"); return; }

                    model.Vinyl v = new model.Vinyl(id, title, artist, genre, year, price, stock);
                    if (!vc.addVinyl(v)) { JOptionPane.showMessageDialog(h, "Duplicate ID, cannot add"); return; }
                    JOptionPane.showMessageDialog(h, "Added successfully");
                    refreshAdminTable(h);
                } catch (NumberFormatException nfe) { JOptionPane.showMessageDialog(h, "Please enter valid numeric values for year, stock, price"); }
                catch (Exception ex) { ex.printStackTrace(); }
            });

            bUpdate.addActionListener(e -> {
                try {
                    Field uf1 = view.homepage.class.getDeclaredField("jTextField1"); uf1.setAccessible(true);
                    Field uf2 = view.homepage.class.getDeclaredField("jTextField2"); uf2.setAccessible(true);
                    Field uf3 = view.homepage.class.getDeclaredField("jTextField3"); uf3.setAccessible(true);
                    Field uf4 = view.homepage.class.getDeclaredField("jTextField4"); uf4.setAccessible(true);
                    Field uf5 = view.homepage.class.getDeclaredField("jTextField5"); uf5.setAccessible(true);
                    Field uf6 = view.homepage.class.getDeclaredField("jTextField6"); uf6.setAccessible(true);
                    Field uf7 = view.homepage.class.getDeclaredField("jTextField7"); uf7.setAccessible(true);
                    String id = ((JTextField) uf1.get(h)).getText();
                    String title = ((JTextField) uf2.get(h)).getText();
                    String artist = ((JTextField) uf3.get(h)).getText();
                    String genre = ((JTextField) uf4.get(h)).getText();
                    int stock = Integer.parseInt(((JTextField) uf5.get(h)).getText());
                    double price = Double.parseDouble(((JTextField) uf6.get(h)).getText());
                    int year = Integer.parseInt(((JTextField) uf7.get(h)).getText());

                    model.Vinyl v = new model.Vinyl(id, title, artist, genre, year, price, stock);
                    if (!vc.updateVinyl(v)) { JOptionPane.showMessageDialog(h, "Update failed: ID not found"); return; }
                    JOptionPane.showMessageDialog(h, "Updated successfully");
                    refreshAdminTable(h);
                } catch (NumberFormatException nfe) { JOptionPane.showMessageDialog(h, "Please enter valid numeric values for year, stock, price"); }
                catch (Exception ex) { ex.printStackTrace(); }
            });

            bDelete.addActionListener(e -> {
                try {
                    Field df = view.homepage.class.getDeclaredField("jTextField1"); df.setAccessible(true);
                    String id = ((JTextField) df.get(h)).getText();
                    if (!vc.deleteVinyl(id)) { JOptionPane.showMessageDialog(h, "Delete failed: ID not found"); return; }
                    JOptionPane.showMessageDialog(h, "Deleted (can undo)");
                    refreshAdminTable(h);
                } catch (Exception ex) { ex.printStackTrace(); }
            });

            bClear.addActionListener(e -> {
                try {
                    for (int i = 1; i <= 7; i++) {
                        Field f = view.homepage.class.getDeclaredField("jTextField" + i);
                        f.setAccessible(true);
                        ((JTextField) f.get(h)).setText("");
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            });

            bUndo.addActionListener(e -> { vc.undoDelete(); refreshAdminTable(h); });

            Field fSearch = view.homepage.class.getDeclaredField("jButton10");
            Field fSortPrice = view.homepage.class.getDeclaredField("jButton11");
            Field fSortYear = view.homepage.class.getDeclaredField("jButton12");
            Field fSortTitle = view.homepage.class.getDeclaredField("jButton13");
            Field fViewAll = view.homepage.class.getDeclaredField("jButton14");
            Field fAddToCart = view.homepage.class.getDeclaredField("jButton15");
            Field fRemoveLast = view.homepage.class.getDeclaredField("jButton16");
            Field fPlaceOrder = view.homepage.class.getDeclaredField("jButton17");
            Field fLogout = view.homepage.class.getDeclaredField("jButton19");
            Field fAdminLogout = view.homepage.class.getDeclaredField("jButton5");
            fSearch.setAccessible(true); fSortPrice.setAccessible(true); fSortYear.setAccessible(true);
            fPlaceOrder.setAccessible(true); fLogout.setAccessible(true); fAdminLogout.setAccessible(true);
            JButton bPO = (JButton) fPlaceOrder.get(h);
            JButton bLogout = (JButton) fLogout.get(h);
            JButton bAdminLogout = (JButton) fAdminLogout.get(h);

            // Robust logout handler: clear current user, show existing login form if present (reuse), hide homepage
            java.awt.event.ActionListener logoutHandler = ev -> {
                try {
                    // clear logged-in user state
                    controller.UserController.currentUser = null;

                    // try to find an existing loginpage window and reuse it
                    boolean shown = false;
                    for (java.awt.Window w : java.awt.Window.getWindows()) {
                        if (w instanceof view.loginpage) {
                            final view.loginpage lp = (view.loginpage) w;
                            javax.swing.SwingUtilities.invokeLater(() -> {
                                lp.setLocationRelativeTo(null);
                                lp.setVisible(true);
                                lp.toFront();
                                lp.requestFocus();
                            });
                            shown = true;
                            break;
                        }
                    }

                    // if none found, create one on EDT
                    if (!shown) {
                        javax.swing.SwingUtilities.invokeLater(() -> {
                            try {
                                view.loginpage lp = new view.loginpage();
                                lp.setLocationRelativeTo(null);
                                lp.setVisible(true);
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                        });
                    }

                    // hide the homepage window (so it can be reused later)
                    if (h != null) h.setVisible(false);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            };

            bLogout.addActionListener(logoutHandler);
            bAdminLogout.addActionListener(logoutHandler);

            // --- user-side buttons: search, sort, view all, cart operations ---
            // reuse fields declared earlier; ensure they're accessible
            fSearch.setAccessible(true); fSortPrice.setAccessible(true); fSortYear.setAccessible(true);
            fSortTitle.setAccessible(true); fViewAll.setAccessible(true); fAddToCart.setAccessible(true); fRemoveLast.setAccessible(true);

            JButton bSearch = (JButton) fSearch.get(h);
            JButton bSP = (JButton) fSortPrice.get(h);
            JButton bSY = (JButton) fSortYear.get(h);
            JButton bST = (JButton) fSortTitle.get(h);
            JButton bVA = (JButton) fViewAll.get(h);
            JButton bATC = (JButton) fAddToCart.get(h);
            JButton bRL = (JButton) fRemoveLast.get(h);

            controller.OrderController oc = controller.UserController.orderController;

            // initial refresh
            refreshAdminTable(h);
            refreshUserTable(h, controller.UserController.vinylController.vinylList);
            refreshSalesHistory(h);
            model.User cu = controller.UserController.currentUser;
            if (cu != null) refreshUserPurchases(h, cu.username);

            bSearch.addActionListener(e -> {
                try {
                    Field fq = view.homepage.class.getDeclaredField("jTextField8"); fq.setAccessible(true);
                    String q = ((JTextField) fq.get(h)).getText();
                    java.util.List<model.Vinyl> results = new java.util.ArrayList<>();
                    for (model.Vinyl v : controller.UserController.vinylController.vinylList) {
                        if (v.title.toLowerCase().contains(q.toLowerCase()) || v.artist.toLowerCase().contains(q.toLowerCase()) || String.valueOf(v.year).equals(q)) {
                            results.add(v);
                        }
                    }
                    refreshUserTable(h, results);
                } catch (Exception ex) { ex.printStackTrace(); }
            });

            bSP.addActionListener(e -> { controller.UserController.vinylController.insertionSortByPrice(); refreshUserTable(h, controller.UserController.vinylController.vinylList); });
            bSY.addActionListener(e -> { controller.UserController.vinylController.selectionSortByYear(); refreshUserTable(h, controller.UserController.vinylController.vinylList); });
            bST.addActionListener(e -> { controller.UserController.vinylController.mergeSortByTitle(); refreshUserTable(h, controller.UserController.vinylController.vinylList); });
            bVA.addActionListener(e -> { refreshUserTable(h, controller.UserController.vinylController.vinylList); });

            bATC.addActionListener(e -> {
                try {
                    Field fid = view.homepage.class.getDeclaredField("jTextField9"); fid.setAccessible(true);
                    Field fqty = view.homepage.class.getDeclaredField("jTextField11"); fqty.setAccessible(true);
                    String id = ((JTextField) fid.get(h)).getText();
                    int qty = Integer.parseInt(((JTextField) fqty.get(h)).getText());
                    model.Vinyl v = controller.UserController.vinylController.linearSearch(id);
                    if (v == null) { JOptionPane.showMessageDialog(h, "Vinyl not found"); return; }
                    if (qty <= 0) { JOptionPane.showMessageDialog(h, "Quantity must be positive"); return; }
                    for (int i = 0; i < qty; i++) oc.addToCart(v);
                    JOptionPane.showMessageDialog(h, "Added to cart");
                } catch (NumberFormatException nfe) { JOptionPane.showMessageDialog(h, "Enter a valid numeric quantity"); }
                catch (Exception ex) { ex.printStackTrace(); }
            });

            bRL.addActionListener(e -> { oc.removeLast(); JOptionPane.showMessageDialog(h, "Removed last item from cart"); });

            bPO.addActionListener(e -> {
                try {
                    model.User cur = controller.UserController.currentUser;
                    if (cur == null) { JOptionPane.showMessageDialog(h, "Please login to place order"); return; }
                    oc.placeOrder(cur.username);
                    JOptionPane.showMessageDialog(h, "Order placed");
                    // refresh tables
                    refreshAdminTable(h);
                    refreshUserTable(h, controller.UserController.vinylController.vinylList);
                    refreshSalesHistory(h);
                    refreshUserPurchases(h, cur.username);
                } catch (Exception ex) { ex.printStackTrace(); }
            });

            // --- register panel buttons ---
            Field fRegUser = view.homepage.class.getDeclaredField("jButton18"); fRegUser.setAccessible(true);
            Field fRegClear = view.homepage.class.getDeclaredField("jButton20"); fRegClear.setAccessible(true);
            Field fRegBack = view.homepage.class.getDeclaredField("jButton21"); fRegBack.setAccessible(true);
            JButton bRegUser = (JButton) fRegUser.get(h);
            JButton bRegClr = (JButton) fRegClear.get(h);
            JButton bRegBack = (JButton) fRegBack.get(h);

            bRegUser.addActionListener(e -> {
                try {
                    Field fu = view.homepage.class.getDeclaredField("jTextField13"); fu.setAccessible(true);
                    Field fp1 = view.homepage.class.getDeclaredField("jPasswordField1"); fp1.setAccessible(true);
                    Field fp2 = view.homepage.class.getDeclaredField("jPasswordField2"); fp2.setAccessible(true);
                    String user = ((JTextField) fu.get(h)).getText();
                    String p1 = new String(((JPasswordField) fp1.get(h)).getPassword());
                    String p2 = new String(((JPasswordField) fp2.get(h)).getPassword());
                    if (!p1.equals(p2)) { JOptionPane.showMessageDialog(h, "Passwords do not match"); return; }
                    if (user.isEmpty() || p1.isEmpty()) { JOptionPane.showMessageDialog(h, "Provide username and password"); return; }
                    controller.UserController uc = new controller.UserController();
                    if (!uc.register(user, p1)) { JOptionPane.showMessageDialog(h, "Username exists"); return; }
                    JOptionPane.showMessageDialog(h, "Registered. You can login now.");
                    // switch back to user view
                    h.showUserOnly();
                    refreshUserTable(h, controller.UserController.vinylController.vinylList);
                } catch (Exception ex) { ex.printStackTrace(); }
            });

            bRegClr.addActionListener(e -> {
                try {
                    Field fu = view.homepage.class.getDeclaredField("jTextField13"); fu.setAccessible(true);
                    Field fp1 = view.homepage.class.getDeclaredField("jPasswordField1"); fp1.setAccessible(true);
                    Field fp2 = view.homepage.class.getDeclaredField("jPasswordField2"); fp2.setAccessible(true);
                    ((JTextField) fu.get(h)).setText("");
                    ((JPasswordField) fp1.get(h)).setText("");
                    ((JPasswordField) fp2.get(h)).setText("");
                } catch (Exception ex) { ex.printStackTrace(); }
            });

            bRegBack.addActionListener(e -> { h.showUserOnly(); });

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Recursively search the container tree for the first JPanel that uses CardLayout.
     */
    private static javax.swing.JPanel findCardPanel(java.awt.Container root) {
        if (root == null) return null;
        if (root instanceof javax.swing.JPanel) {
            java.awt.LayoutManager lm = root.getLayout();
            if (lm instanceof java.awt.CardLayout) {
                return (javax.swing.JPanel) root;
            }
        }
        for (java.awt.Component c : root.getComponents()) {
            if (c instanceof java.awt.Container) {
                javax.swing.JPanel found = findCardPanel((java.awt.Container) c);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void refreshAdminTable(view.homepage h) {
        try {
            controller.VinylController vc = controller.UserController.vinylController;
            Field t1 = view.homepage.class.getDeclaredField("jTable1"); t1.setAccessible(true);
            javax.swing.JTable table = (javax.swing.JTable) t1.get(h);
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (model.Vinyl v : vc.vinylList) {
                model.addRow(new Object[]{v.id, v.title, v.artist, v.genre, v.stock, v.price, v.year});
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private static void refreshUserTable(view.homepage h, java.util.List<model.Vinyl> list) {
        try {
            Field t3 = view.homepage.class.getDeclaredField("jTable3"); t3.setAccessible(true);
            javax.swing.JTable table = (javax.swing.JTable) t3.get(h);
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (model.Vinyl v : list) {
                model.addRow(new Object[]{v.id, v.title, v.artist, v.genre, v.year, v.price, v.stock});
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private static void refreshSalesHistory(view.homepage h) {
        try {
            Field t2 = view.homepage.class.getDeclaredField("jTable2"); t2.setAccessible(true);
            javax.swing.JTable table = (javax.swing.JTable) t2.get(h);
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) table.getModel();
            model.setRowCount(0);
            java.util.List<model.Purchase> list = controller.UserController.orderController.purchases;
            for (model.Purchase p : list) {
                model.addRow(new Object[]{p.vinylId, p.title, p.quantity, p.totalPrice});
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private static void refreshUserPurchases(view.homepage h, String username) {
        try {
            Field t4 = view.homepage.class.getDeclaredField("jTable4"); t4.setAccessible(true);
            javax.swing.JTable table = (javax.swing.JTable) t4.get(h);
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) table.getModel();
            model.setRowCount(0);
            java.util.List<model.Purchase> list = controller.UserController.orderController.purchases;
            for (model.Purchase p : list) {
                if (p.username.equals(username)) {
                    model.addRow(new Object[]{p.vinylId, p.title, p.quantity, p.totalPrice});
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }
}
