package data;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;

import entities.Presentation;
import entities.Purchase;
import entities.PurchasePresentationDTO;
import entities.User;

public class PurchaseDAO {

	private DbConnection db = new DbConnection();
	
	public Purchase searchByUserAndPresentation(Purchase p) throws Exception{
		
		PreparedStatement stmt = null;
		ResultSet rs = null;
		Connection conn = null;
		
		try {
			conn= db.getConnection();
			Purchase pur = null;
			stmt = conn.prepareStatement("select user_id, presentation_id, quantity, total_price from purchase where user_id = ? and presentation_id = ?");

			stmt.setInt(1, p.getUser().getId());
			stmt.setInt(2, p.getPresentation().getId());
			
			rs = stmt.executeQuery();
			
			if(rs!= null && rs.next()) {
				pur = new Purchase();
				
				User u = new User();
				u.setId(rs.getInt("user_id"));
				pur.setUser(u);
				
				Presentation pre = new Presentation();
				pre.setId(rs.getInt("presentation_id"));
				pur.setPresentation(pre);
				
				pur.setQuantity(rs.getInt("quantity"));
		        pur.setTotalPrice(rs.getBigDecimal("total_price"));
			}
			
			return pur;
			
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
	
	public LinkedList<Purchase> searchAllNotFinishedByUser(User u) throws Exception{
		
		LinkedList<Purchase> purchases = new LinkedList<>();
		
		PreparedStatement stmt = null;
		ResultSet rs = null;
		Connection conn = null;
		
		try {
			conn= db.getConnection();
			stmt = conn.prepareStatement(
					"SELECT p.user_id, p.presentation_id, p.quantity, p.total_price " +
				    "FROM purchase p " +
				    "INNER JOIN presentation pr ON p.presentation_id = pr.event_id " +
				    "INNER JOIN event e ON pr.event_id = e.id " +
				    "WHERE p.user_id = ? " +
				    "AND TIMESTAMP(pr.day, e.endTime) > NOW()"
				);

			stmt.setInt(1, u.getId());
			
			rs = stmt.executeQuery();
			
			while(rs!= null && rs.next()) {
				Purchase pur = new Purchase();
				
				User user = new User();
				user.setId(rs.getInt("user_id"));
				pur.setUser(user);
				
				Presentation pre = new Presentation();
				pre.setId(rs.getInt("presentation_id"));
				pur.setPresentation(pre);
				
				pur.setQuantity(rs.getInt("quantity"));
		        pur.setTotalPrice(rs.getBigDecimal("total_price"));
		        
		        purchases.add(pur);
			}
			
			return purchases;
			
		} catch (SQLException e) {
			e.printStackTrace();
			throw new Exception("La operación no pudo completarse debido a un error en la base de datos.");
		} finally {
			try {
				if(rs != null)
					rs.close();
				if(stmt != null)
					stmt.close();
				db.releaseConnection();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	
	public LinkedList<Purchase> searchAllByPresentation(Presentation pre) throws Exception {
			
			PreparedStatement stmt = null;
			ResultSet rs = null;
			Connection conn = null;
			
			try {
				conn= db.getConnection();
				LinkedList<Purchase> purchases = new LinkedList<>();
				stmt = conn.prepareStatement("select user_id, presentation_id, quantity, total_price from purchase where presentation_id = ?");
	
				stmt.setInt(1, pre.getId());
				
				rs = stmt.executeQuery();
				
				while(rs!= null && rs.next()) {
					Purchase pur = new Purchase();
					
					User u = new User();
					u.setId(rs.getInt("user_id"));
					pur.setUser(u);
					
					Presentation p = new Presentation();
					p.setId(rs.getInt("presentation_id"));
					pur.setPresentation(p);
					
					pur.setQuantity(rs.getInt("quantity"));
			        pur.setTotalPrice(rs.getBigDecimal("total_price"));
			        
			        purchases.add(pur);
				}
				
				return purchases;
				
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
	
	public LinkedList<PurchasePresentationDTO> searchAllByUser(User user) throws Exception{
		
		PreparedStatement stmt = null;
		ResultSet rs = null;
		Connection conn = null;
		
		try {
			conn= db.getConnection();
			LinkedList<PurchasePresentationDTO> purchasesWithPre = new LinkedList<>();
			stmt = conn.prepareStatement("SELECT pu.user_id, pu.presentation_id, pu.quantity, pu.total_price, "
			        + "e.title, e.description, e.startTime, e.endTime, e.status, "
			        + "pr.day, pr.capacity, pr.price "
			        + "FROM purchase pu "
			        + "INNER JOIN presentation pr ON pu.presentation_id = pr.event_id "
			        + "INNER JOIN event e ON pr.event_id = e.id "
			        + "WHERE pu.user_id = ? "
			        + "ORDER BY "
			        + "CASE e.status "
			        + "  WHEN 'Empezado' THEN 1 "
			        + "  WHEN 'Creado' THEN 2 "
			        + "  WHEN 'Terminado' THEN 3 "
			        + "  ELSE 4 "
			        + "END ASC, "
			        + "pr.day ASC, "
			        + "e.startTime ASC");

			stmt.setInt(1, user.getId());
			
			rs = stmt.executeQuery();
			
			while(rs!= null && rs.next()) {
				
				User u = new User();
				u.setId(rs.getInt("user_id"));

		        Presentation pre = new Presentation();
	            pre.setId(rs.getInt("presentation_id"));
	            pre.setTitle(rs.getString("title"));
	            pre.setDescription(rs.getString("description"));
	            pre.setStartTime(rs.getTime("startTime").toLocalTime());
	            pre.setEndTime(rs.getTime("endTime").toLocalTime());
	            pre.setStatus(rs.getString("status"));
	            pre.setDay(rs.getDate("day").toLocalDate());
	            pre.setCapacity(rs.getInt("capacity"));
	            pre.setPrice(rs.getBigDecimal("price"));

				Purchase pur = new Purchase();
				pur.setUser(u);
				pur.setPresentation(pre);
				pur.setQuantity(rs.getInt("quantity"));
		        pur.setTotalPrice(rs.getBigDecimal("total_price"));
		        
	            PurchasePresentationDTO purPreDTO = new PurchasePresentationDTO();
	            purPreDTO.setPurchase(pur);
	            purPreDTO.setPresentation(pre);
	            
		        purchasesWithPre.add(purPreDTO);
			}
			
			return purchasesWithPre;
			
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
	
	public void addWithCapacityCheck(Purchase newPur) throws Exception {
		//Primero lo hago con solo la logica de la primera compra
		PreparedStatement stmtSelectPresentations = null;
		ResultSet rsSelectPresentations = null;
		
		PreparedStatement stmtTicketsSold = null;
		ResultSet rsTicketsSold = null;
		
		PreparedStatement stmtSavePurchase = null;
		
		PreparedStatement stmtCheckPreviousPurchase = null;
		ResultSet rsCheckPreviousPurchase = null;
		
		PreparedStatement stmtUpdatePurchase = null;
		
	    Connection conn = null;
	    

	    try {
	        conn = db.getConnection();
	        //como vamos a hacer varias consultas juntas, desactivamos el autocomit para que solo se ejecute cuando hacemos el conn.commit()
	        conn.setAutoCommit(false);

	        int capacity;
	        BigDecimal price;
	        
	        // 1) busco la presentación y bloqueo su fila con el for update. hace esperar a otra transaccion que quiera hacer algo con esos datos hasta que la transaccion actual termine
	        stmtSelectPresentations = conn.prepareStatement("SELECT capacity, price " +
		            "FROM presentation " +
		            "WHERE event_id = ? FOR UPDATE");
	        
	        stmtSelectPresentations.setInt(1, newPur.getPresentation().getId());
	        
	        rsSelectPresentations = stmtSelectPresentations.executeQuery();
	        
	        if (rsSelectPresentations != null && rsSelectPresentations.next()) {
	            capacity = rsSelectPresentations.getInt("capacity");
	            price = rsSelectPresentations.getBigDecimal("price");
	        } else {
	            throw new Exception("La presentación no existe.");
	        }

	        // 2) busco todas las entradas compradas para esta presentación
	        int ticketsSold = 0;

	        stmtTicketsSold = conn.prepareStatement("SELECT COALESCE(SUM(quantity), 0) AS ticketsSold " +
		            "FROM purchase WHERE presentation_id = ?");
	        
	        stmtTicketsSold.setInt(1, newPur.getPresentation().getId());
	        
	        rsTicketsSold = stmtTicketsSold.executeQuery();
	        
	        if (rsTicketsSold != null && rsTicketsSold.next()) {
	        	ticketsSold = rsTicketsSold.getInt("ticketsSold");
	        } 
	        
	        // 3) verifico si hay cupo para las nuevas entradas
	        int availableTickets = capacity - ticketsSold;

	        if (newPur.getQuantity() > availableTickets) {
	            throw new Exception("No hay cupo suficiente. Solo quedan: " + availableTickets +" disponibles.");
	        }
	        
	        // 4) reviso si tiene otra compra, si tiene hago el update y si no el insert. luego commit
        	int oldTickets =0;
        	
	        stmtCheckPreviousPurchase = conn.prepareStatement("SELECT quantity as oldTickets, total_price as oldTotalPrice " +
	        		"FROM purchase where user_id = ? and presentation_id = ?");
	        stmtCheckPreviousPurchase.setInt(1, newPur.getUser().getId());
	        stmtCheckPreviousPurchase.setInt(2, newPur.getPresentation().getId());
	        
	        rsCheckPreviousPurchase = stmtCheckPreviousPurchase.executeQuery();
	        
	        if (rsCheckPreviousPurchase != null && rsCheckPreviousPurchase.next()) {
	        	//calculo total price pero teniendo en cuenta el precio anterior de las entradas
	        	oldTickets = rsCheckPreviousPurchase.getInt("oldTickets");
	        	BigDecimal oldTotalPrice = rsCheckPreviousPurchase.getBigDecimal("oldTotalPrice");
	        	
	        	int actualTickets = newPur.getQuantity()+ oldTickets;
	        	newPur.setQuantity(actualTickets);
	        	
	        	//calculo solamente el importe de las entradas nuevas
	        	BigDecimal newTicketsPrice = price.multiply(BigDecimal.valueOf(newPur.getQuantity() - oldTickets));
	        	//sumo el total viejo + las nuevas
	        	BigDecimal totalPrice = oldTotalPrice.add(newTicketsPrice);

		        newPur.setTotalPrice(totalPrice);
	        	//actualizo la tabla
		        
		        stmtUpdatePurchase = conn.prepareStatement("update purchase set quantity = ?, total_price = ? where user_id = ? and presentation_id = ? ");
		        stmtUpdatePurchase.setInt(1, newPur.getQuantity());
		        stmtUpdatePurchase.setBigDecimal(2, newPur.getTotalPrice());
		        stmtUpdatePurchase.setInt(3, newPur.getUser().getId());
		        stmtUpdatePurchase.setInt(4, newPur.getPresentation().getId());

		        stmtUpdatePurchase.executeUpdate();

	        } else {
	            //calculo total price
		        BigDecimal totalPrice = price.multiply(BigDecimal.valueOf(newPur.getQuantity()));

		        newPur.setTotalPrice(totalPrice);
		        
		        // Inserto la compra
		        stmtSavePurchase = conn.prepareStatement("INSERT INTO purchase " +
		            "(user_id, presentation_id, quantity, total_price) " +
		            "VALUES (?, ?, ?, ?)");

		        stmtSavePurchase.setInt(1, newPur.getUser().getId());
		        stmtSavePurchase.setInt(2, newPur.getPresentation().getId());
		        stmtSavePurchase.setInt(3, newPur.getQuantity());
		        stmtSavePurchase.setBigDecimal(4, newPur.getTotalPrice());

		        stmtSavePurchase.executeUpdate();        	
	        }


	        // 5) Confirmo la transacción
	        conn.commit();

	    } catch (Exception e) {
	    	e.printStackTrace(); 
	    	//el catch agarra cualquier exepcion y trata de hacer un rollback
	        if (conn != null) {
	            try {
	                conn.rollback();
	                //este rollback puede fallar por eso esta con un try-catch tambien
	            } catch (SQLException rollbackError) {
	                e.addSuppressed(rollbackError); //addSuppressed lo guarda como error secundario
	            }
	        }
	        
	        if (e instanceof SQLException) {
	        	throw new Exception("La operación no pudo completarse debido a un error en la base de datos.");
	        }
	        throw e; //al mandarlo asi en vez de con e.printStackTrace() el error se propaga a las otras capas, por lo que puedo recuperarlo y mostrarlo.
	    } finally {
	    	try {
	    		
	    		if (rsSelectPresentations != null) {
	    			rsSelectPresentations.close();
	    		}
	    		
	    		if(stmtSelectPresentations != null) {
	    			stmtSelectPresentations.close();
	    		}
	    		
	    		if (rsTicketsSold != null) {
	    			rsTicketsSold.close();
	    		}
	    		
	    		if(stmtTicketsSold != null) {
	    			stmtTicketsSold.close();
	    		}

	    		if(stmtSavePurchase != null) {
	    			stmtSavePurchase.close();
	    		}

	    		if(rsCheckPreviousPurchase != null) {
	    			rsCheckPreviousPurchase.close();
	    		}
	    		
	    		
	    		if(stmtCheckPreviousPurchase != null) {
	    			stmtCheckPreviousPurchase.close();
	    		}
	    		
	    		if(stmtUpdatePurchase != null) {
	    			stmtUpdatePurchase.close();
	    		}
	    			    			
	    		if (conn != null) {
	    			conn.setAutoCommit(true);
	    		}
	    		db.releaseConnection();
	    		
	    	} catch (SQLException e) {
	    		e.printStackTrace();
	    	}
	    }
	}


}

