package data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;
import java.time.LocalDateTime;



import entities.Presentation;
import entities.Review;
import entities.User;

public class ReviewDAO {

	private DbConnection db = new DbConnection();
	

	
	//searchByPresentation(Presentation pre) -----------------------------------------------------------------------------------------------------
	public LinkedList<Review> searchByPresentation(Presentation pre) throws Exception {
			
			PreparedStatement stmt = null;
			ResultSet rs = null;
			Connection conn = null;
			
			try {
				conn= db.getConnection();
				LinkedList<Review> reviews = new LinkedList<>();
				stmt = conn.prepareStatement("select r.user_id, r.content, r.score, r.date_time, u.name, u.surname "
												+ "from review r "
												+ "inner join user u on u.id = r.user_id "
												+ "where presentation_id = ?");
	
				stmt.setInt(1, pre.getId());
				
				rs = stmt.executeQuery();
				
				while(rs!= null && rs.next()) {
					User usr = new User();
					usr.setId(rs.getInt("user_id"));
					usr.setName(rs.getString("name"));
					usr.setSurname(rs.getString("surname"));
					
					Review rev = new Review();
					rev.setUser(usr);
					rev.setContent(rs.getString("content"));
					rev.setScore(rs.getDouble("score"));
					rev.setDateTime(rs.getObject("date_time", LocalDateTime.class));
			        
					reviews.add(rev);
				}
				
				return reviews;
				
			} catch (SQLException e) {
				e.printStackTrace();
				throw new Exception("La operación no pudo completarse debido a un error en la base de datos.");
			} finally {
				try {
					if(rs != null)rs.close();
					if(stmt != null)stmt.close();
					db.releaseConnection();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
	
	
	

	//search(Presentation pre, User usr) -----------------------------------------------------------------------------------------------------
	public Review search(Presentation pre, User usr) throws Exception {
			
			PreparedStatement stmt = null;
			ResultSet rs = null;
			Connection conn = null;
			
			try {
				conn= db.getConnection();
				Review rev = null;
				stmt = conn.prepareStatement("select r.user_id, r.content, r.score, r.date_time, u.name, u.surname "
												+ "from review r "
												+ "inner join user u on u.id = r.user_id "
												+ "where presentation_id = ? and user_id = ?");
	
				stmt.setInt(1, pre.getId());
				stmt.setInt(2, usr.getId());
				
				rs = stmt.executeQuery();
				
				if(rs!= null && rs.next()) {
					usr.setName(rs.getString("name"));
					usr.setSurname(rs.getString("surname"));
					
					rev = new Review();
					rev.setUser(usr);
					rev.setContent(rs.getString("content"));
					rev.setScore(rs.getDouble("score"));
					rev.setDateTime(rs.getObject("date_time", LocalDateTime.class));
			        
				}
				
				return rev;
				
			} catch (SQLException e) {
				e.printStackTrace();
				throw new Exception("La operación no pudo completarse debido a un error en la base de datos.");
			} finally {
				try {
					if(rs != null)rs.close();
					if(stmt != null)stmt.close();
					db.releaseConnection();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
	
	
	


	
	//add(Review newRev, Presentation pre) --------------------------------------------------------------------------------------------------------------------
	public void add(Review newRev, Presentation pre) throws Exception {
		PreparedStatement stmt = null;
		Connection conn = null;
		
		
		try {
			conn= db.getConnection();
			
			stmt = conn.prepareStatement("insert into review(user_id, presentation_id, content, score, date_time ) values(?, ?, ?, ?, ?)"); 
			stmt.setInt(1, newRev.getUser().getId());
			stmt.setInt(2, pre.getId());
			stmt.setString(3, newRev.getContent());
			stmt.setDouble(4, newRev.getScore());
			stmt.setObject(5, newRev.getDateTime());

			
			stmt.executeUpdate();
			
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new Exception("La operación no pudo completarse debido a un error en la base de datos.");
		} finally {
			//cerrar las conexiones para que no consuman recursos
			try {
				if(stmt != null)stmt.close();
				db.releaseConnection();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			
		}
	}
	
	
	
	
	
	//update(Review updRev, Presentation pre -----------------------------------------------------------------------------------------
	public void update(Review updRev, Presentation pre) throws Exception {
		PreparedStatement stmt = null;
		Connection conn = null;	
		

		try {
			conn= db.getConnection();
			stmt = conn.prepareStatement("update review set content = ?, score = ?, date_time = ? where user_id = ? and presentation_id = ?");
			stmt.setString(1, updRev.getContent());
			stmt.setDouble(2, updRev.getScore());
			stmt.setObject(3, updRev.getDateTime());
			stmt.setInt(4, updRev.getUser().getId());
			stmt.setInt(5, pre.getId());
			

			stmt.executeUpdate();
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new Exception("La operación no pudo completarse debido a un error en la base de datos.");
		} finally {
			//cerrar las conexiones para que no consuman recursos
			try {
				if(stmt != null)stmt.close();
				db.releaseConnection();
			} catch (SQLException e) {
				e.printStackTrace();
			}	
		}

	} 
	
	
	
	
	
	
	//delete(Review updRev, Presentation pre) -----------------------------------------------------------------------------------------
		public void delete(Review updRev, Presentation pre) throws Exception {
			PreparedStatement stmt = null;
			Connection conn = null;
			
			try {
				conn= db.getConnection();
				stmt = conn.prepareStatement("delete from review where user_id = ? and presentation_id = ?");

				stmt.setInt(1, updRev.getUser().getId());
				stmt.setInt(2, pre.getId());

				stmt.executeUpdate();

			} catch (SQLException e) {
				e.printStackTrace();
				throw new Exception("La operación no pudo completarse debido a un error en la base de datos.");
			} finally {
				//cerrar las conexiones para que no consuman recursos
				try {
					if(stmt != null)stmt.close();
					db.releaseConnection();
				} catch (SQLException e) {
					e.printStackTrace();
				}	
			}
	
		}

}

