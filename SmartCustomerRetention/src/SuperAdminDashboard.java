import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Platform-level dashboard. Shopkeepers cannot access this screen. */
public class SuperAdminDashboard extends JFrame {
    private final Color navy=new Color(20,32,55), bg=new Color(245,247,251), blue=new Color(59,130,246);
    private JLabel shopsCount;
    private DefaultTableModel activityModel;
    private UserManagementPanel shopkeeperPanel;
    public SuperAdminDashboard() {
        setTitle("SmartRetain | Super Admin Console"); setSize(1120,720); setMinimumSize(new Dimension(900,600));
        setDefaultCloseOperation(EXIT_ON_CLOSE); setLocationRelativeTo(null); setLayout(new BorderLayout());
        JPanel side=new JPanel(); side.setPreferredSize(new Dimension(235,0)); side.setBackground(navy); side.setLayout(new BoxLayout(side,BoxLayout.Y_AXIS)); side.setBorder(new EmptyBorder(30,22,25,22));
        JLabel brand=new JLabel("SmartRetain"); brand.setForeground(Color.WHITE); brand.setFont(new Font("Segoe UI",Font.BOLD,25));
        JLabel tag=new JLabel("SUPER ADMIN CONSOLE"); tag.setForeground(new Color(170,190,215)); tag.setFont(new Font("Segoe UI",Font.PLAIN,10));
        side.add(brand); side.add(Box.createVerticalStrut(7)); side.add(tag); side.add(Box.createVerticalGlue());
        JButton logout=button("Logout",new Color(190,65,75)); logout.addActionListener(e->{dispose();new LoginFrame().setVisible(true);}); side.add(logout);
        add(side,BorderLayout.WEST);
        JPanel content=new JPanel(new BorderLayout(18,18)); content.setBackground(bg); content.setBorder(new EmptyBorder(28,30,28,30));
        JPanel heading=new JPanel(new BorderLayout()); heading.setOpaque(false);
        JLabel title=new JLabel("Platform Overview"); title.setFont(new Font("Segoe UI",Font.BOLD,27)); title.setForeground(navy);
        JLabel sub=new JLabel("Manage shopkeeper accounts and monitor platform activity"); sub.setForeground(new Color(115,125,145));
        JPanel words=new JPanel(new GridLayout(2,1,0,5)); words.setOpaque(false); words.add(title); words.add(sub); heading.add(words,BorderLayout.WEST);
        JButton refresh=button("Refresh Data",blue); refresh.addActionListener(e->refreshAll()); heading.add(refresh,BorderLayout.EAST); content.add(heading,BorderLayout.NORTH);
        JTabbedPane tabs=new JTabbedPane(); tabs.setFont(new Font("Segoe UI",Font.BOLD,13));
        JPanel overview=new JPanel(new BorderLayout(15,15)); overview.setOpaque(false);
        JPanel stats=new JPanel(new GridLayout(1,2,15,15)); stats.setOpaque(false);
        shopsCount=statCard("Registered Shopkeepers","0"); stats.add(shopsCount.getParent());
        JLabel info=statCard("System Role","Super Admin"); stats.add(info.getParent());
        overview.add(stats,BorderLayout.NORTH);
        JLabel note=new JLabel("  Super Admin can monitor accounts. Shopkeepers manage their own customers, products and purchases."); note.setFont(new Font("Segoe UI",Font.PLAIN,14)); note.setForeground(new Color(75,85,105)); note.setOpaque(true); note.setBackground(Color.WHITE); note.setBorder(new EmptyBorder(20,18,20,18)); overview.add(note,BorderLayout.CENTER);
        tabs.addTab("Overview",overview);
        shopkeeperPanel = new UserManagementPanel();
        tabs.addTab("Shopkeepers", shopkeeperPanel);
        String[] cols={"Name","Username","Login Date & Time"}; activityModel=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable activity=new JTable(activityModel); styleTable(activity); tabs.addTab("Login Activity",new JScrollPane(activity));
        content.add(tabs,BorderLayout.CENTER); add(content,BorderLayout.CENTER); refreshAll(); setVisible(true);
    }
    private JLabel statCard(String title,String value){
        JPanel card=new JPanel(new BorderLayout(6,12)); card.setBackground(Color.WHITE); card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225,231,240)),new EmptyBorder(20,22,20,22)));
        JLabel t=new JLabel(title); t.setForeground(new Color(110,120,140)); t.setFont(new Font("Segoe UI",Font.PLAIN,13)); JLabel v=new JLabel(value); v.setForeground(blue); v.setFont(new Font("Segoe UI",Font.BOLD,28)); card.add(t,BorderLayout.NORTH);card.add(v,BorderLayout.CENTER); return v;
    }
    private JButton button(String text,Color color){JButton b=new JButton(text);b.setFont(new Font("Segoe UI",Font.BOLD,12));b.setForeground(Color.WHITE);b.setBackground(color);b.setFocusPainted(false);b.setBorder(new EmptyBorder(11,17,11,17));b.setCursor(new Cursor(Cursor.HAND_CURSOR));b.addMouseListener(new java.awt.event.MouseAdapter(){public void mouseEntered(java.awt.event.MouseEvent e){b.setBackground(color.darker());}public void mouseExited(java.awt.event.MouseEvent e){b.setBackground(color);}});return b;}
    private void styleTable(JTable t){t.setRowHeight(36);t.setFont(new Font("Segoe UI",Font.PLAIN,13));t.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,12));t.setGridColor(new Color(235,238,243));}
    private void refreshAll(){if(shopkeeperPanel!=null)shopkeeperPanel.refreshUsers();int count=0;File f=new File("users.csv");if(f.exists())try(BufferedReader r=new BufferedReader(new FileReader(f,StandardCharsets.UTF_8))){while(r.readLine()!=null)count++;}catch(IOException ignored){} shopsCount.setText(String.valueOf(count));loadActivity();}
    private void loadActivity(){activityModel.setRowCount(0);File f=new File("login_activity.csv");if(!f.exists())return;try(BufferedReader r=new BufferedReader(new FileReader(f,StandardCharsets.UTF_8))){String line;while((line=r.readLine())!=null){String[] a=line.split("\\|",-1);if(a.length>=3)try{String n=new String(Base64.getDecoder().decode(a[0]),StandardCharsets.UTF_8);String u=new String(Base64.getDecoder().decode(a[1]),StandardCharsets.UTF_8);activityModel.addRow(new Object[]{n,u,a[2]});}catch(Exception ignored){}}}catch(IOException ignored){}}
}
