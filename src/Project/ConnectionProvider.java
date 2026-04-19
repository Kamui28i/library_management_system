
        /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Project;
import java.sql.*;
/**
 *
 * @author iancu
 */
public class ConnectionProvider {
    public static Connection getCon() {
        try {
            Class.forName("org.sqlite.JDBC");
            Connection con = DriverManager.getConnection("jdbc:sqlite:library.db");
            
            try (Statement st = con.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS book (" +
                           "bookID TEXT PRIMARY KEY, " +
                           "title TEXT, " +
                           "author TEXT, " +
                           "publishing_year TEXT, " +
                           "genre TEXT, " +
                           "book_description TEXT, " +
                           "price TEXT, " +
                           "id_image BLOB)");
                st.execute("CREATE TABLE IF NOT EXISTS member (" +
                           "memberID TEXT PRIMARY KEY, " +
                           "name TEXT, " +
                           "fatherI TEXT, " +
                           "gender TEXT, " +
                           "b_day TEXT)");
                st.execute("CREATE TABLE IF NOT EXISTS issue (" +
                           "bookID TEXT, " +
                           "memberID TEXT, " +
                           "issueDate TEXT, " +
                           "dueDate TEXT)");
                try { st.execute("ALTER TABLE issue ADD COLUMN returnDate TEXT DEFAULT 'N/A'"); } catch(Exception e) {}
                try { st.execute("ALTER TABLE issue ADD COLUMN status TEXT DEFAULT 'Issued'"); } catch(Exception e) {}
            }
            return con; 
        } catch(Exception e) {
            System.out.println(e);
            return null;
        }
    }
}
