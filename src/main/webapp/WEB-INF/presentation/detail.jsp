<%@page import="entities.Review"%>
<%@page import="entities.Purchase"%>
<%@page import="entities.Presentation"%>
<%@page import="entities.Item"%>
<%@page import="java.util.LinkedList"%>
<%@ page import="java.time.format.DateTimeFormatter" %>

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<!DOCTYPE html>

<html>

<head>
    <title>One presentation</title>
    <%@ include file="/WEB-INF/common/head.jsp" %>
    <% 
    	Presentation pre = (Presentation) request.getAttribute("onePresentation"); 
    	Purchase pur = (Purchase) request.getAttribute("onePurchase");
    	Review rev = (Review) request.getAttribute("oneReview");
    	LinkedList<Review> revs = (LinkedList<Review>) request.getAttribute("allReviews");
    	
    	String errorMessage = (String) request.getAttribute("errorMessage");
    	String purchaseErrorMessage = (String) request.getAttribute("purchaseErrorMessage");
       	String reviewErrorMessage = (String) session.getAttribute("reviewErrorMessage");
    	session.removeAttribute("reviewErrorMessage");
    	if (errorMessage == null) {
    		errorMessage = reviewErrorMessage;
    	}
    	
    	String from = (String) request.getAttribute("from");
    %>
</head>

<body>
    <!-- Navbar -->
    <%@ include file="/WEB-INF/common/navbar.jsp" %>


    <!-- Titulo y botones -->
    <div class="container mt-4 mb-5">

		<div class="d-flex flex-column flex-sm-row justify-content-between align-items-sm-center gap-3 mb-2">
    		<h1><%= pre.getTitle() %></h1>
    		<div class="d-flex gap-2 ms-sm-auto">
	    		<%
	    			//Para que el boton vuelva a la pagina de donde vino
	    			String backUrl = "PresentationServlet?operation=userList";
	    		
	    			if ("index".equals(from)){
	    				backUrl = request.getContextPath() + "/";
	    			} else if ("purchases".equals(from)){
	    				backUrl = "UserServlet?operation=edit&tab=purchases";
	    			}
	    		%>
        		<a href="<%=backUrl%>" class="btn btn-secondary text-nowrap text-center"> Regresar </a>
    		</div>
		</div>
		
		<!-- Mensajes de error -->
		<%if(errorMessage != null){%>
			<div class="alert alert-danger" role="alert">
 				<%= errorMessage %>
			</div>
		<%}%>
		
		<div class="d-flex flex-column flex-md-row align-items-md-center align-items-start gap-4 mb-3"></div>
		
        
        <div class="card shadow-sm">
            <div class="card-body">
                <div class="d-flex flex-column flex-md-row align-items-center">
                    <div class="ms-0 ms-md-4 mb-3 mt-md-0">
                        <%= pre.getDescription() %>
                        <br>
                        <% if (pre.getStatus().equals("Creado")) { %>
                            <i class="bi bi-hourglass-split"></i>
                            <b>Estado: </b> Aún no ha comenzado.
                        <% } else if (pre.getStatus().equals("Empezado")) { %>
                            <i class="bi bi-play-circle-fill text-success"></i>
                            <b>Estado: </b> Se encuentra en curso.
                        <% } else if (pre.getStatus().equals("Terminado")) { %>
                        	<i class="bi bi-check-circle-fill"></i>
                            <b>Estado: </b> Ha concluido.
                        <% }  %>
                        <br>
                        <i class="bi bi-calendar-event"></i>
                        <b>El día </b><%= pre.getDay().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) %> <br>
                        <i class="bi bi-clock"></i>                        
                        <b>Desde las </b><%= pre.getStartTime() %> <b> hasta las </b><%= pre.getEndTime() %>
                        <br>
                        <i class="bi bi-cash-stack"></i> 
                        <b>Precio: </b> $<%= pre.getPrice().intValue() %>
                    </div>
                </div>
            </div>
        </div>


        <!-- Artículos  -->
        <% LinkedList<Item> items = pre.getItems(); %>
        <% if (items != null && !items.isEmpty()) { %>
            <h3 class="mt-4 mb-3 text-center">Artículos</h3>
            
            
            <div class="position-relative px-5 mx-auto" style="max-width: 750px;">
                
                <div id="carouselItems" class="carousel slide shadow-sm border rounded bg-white" data-bs-ride="carousel">
                    <div class="carousel-inner p-4">
                        <% boolean isFirst = true;
                        for (Item item : items) { %>
                            <div class="carousel-item <%= isFirst ? "active" : "" %>">
	                            <a href="ItemServlet?operation=detail&id=<%= item.getId() %>&from=presentation&eventId=<%= pre.getId() %>"
	                            	class="text-decoration-none text-dark">
	                                <div class="row align-items-center">
	                                    <!-- Columna de la Imagen -->
	                                    <div class="col-12 col-sm-4 text-center mb-3 mb-sm-0">
	                                        <img src="<%= item.getPicture() %>" class="img-fluid rounded border" alt="<%= item.getName() %>" style="max-height: 150px; object-fit: cover;">
	                                    </div>
	                                    <!-- Columna de Datos -->
	                                    <div class="col-12 col-sm-8 text-start">
	                                        <h5 class="fw-bold mb-1"><%= item.getName() %></h5>
	                                        <p class="text-muted small mb-2"><%= item.getDescription() %></p>
	                                        <% if (item.getCategory() != null) { %>
	                                            <span class="badge bg-secondary"><%= item.getCategory().getName() %></span>
	                                        <% } %>
	                                    </div>
	                                </div>
	                        	</a>
                            </div>
                           
                        <% isFirst = false; } %>
                    </div>
                </div>
                
				<% if(pre.getItems().size() > 1){ %>
             	   <!-- Botón Izquierdo Flecha  -->
                	<button class="carousel-control-prev" type="button" data-bs-target="#carouselItems" data-bs-slide="prev" style="width: 40px; left: 0; opacity: 1;">
                    	<svg xmlns="http://w3.org" width="32" height="32" fill="#555" class="bi bi-chevron-left" viewBox="0 0 16 16">
                        	<path fill-rule="evenodd" d="M11.354 1.646a.5.5 0 0 1 0 .708L5.707 8l5.647 5.646a.5.5 0 0 1-.708.708l-6-6a.5.5 0 0 1 0-.708l6-6a.5.5 0 0 1 .708 0z"/>
                    	</svg>
                    	<span class="visually-hidden">Anterior</span>
                	</button>

                	<!-- Botón Derecho Flecha -->
                	<button class="carousel-control-next" type="button" data-bs-target="#carouselItems" data-bs-slide="next" style="width: 40px; right: 0; opacity: 1;">
	                    <svg xmlns="http://w3.org" width="32" height="32" fill="#555" class="bi bi-chevron-right" viewBox="0 0 16 16">
    	                    <path fill-rule="evenodd" d="M4.646 1.646a.5.5 0 0 1 .708 0l6 6a.5.5 0 0 1 0 .708l-6 6a.5.5 0 0 1-.708-.708L10.293 8 4.646 2.354a.5.5 0 0 1 0-.708z"/>
        	            </svg>
            	        <span class="visually-hidden">Siguiente</span>
                	</button>
                
                <% } %>

            </div>
        <% } %>
        <!-- Boton compra -->
		<% if(!pre.getStatus().equals("Terminado")){ %>
			<div class=" mt-4">
				<% if (userDTO != null){ %>
					<div class="d-flex justify-content-center">
				    	<button type="button" class="btn btn-success text-nowrap " data-bs-toggle="modal" data-bs-target="#purchaseModal">
				        	Comprar Entradas
				    	</button>
			    	</div>
				<%} else { %>
					<div class="alert alert-info text-center">
						<a href="login.jsp">Inicia sesión</a> para comprar tus entradas.
				    </div>
				<%} %>
			</div>
		<%} %>
		
			
			
			
			
			
			
		<!-- Reseñas  -->
		<% if (pre.getStatus().equals("Terminado")){ %>
			<%if(userDTO!=null){ %>
				<!-- Cartel de no poder sacar entradas -->
				<div class="alert alert-secondary text-center mt-4">
					No se puede sacar entradas para esta presentacion por que ha terminado.
				</div>
			<%} %>
			
			<div class="mt-4">
				<!-- Formulario para Agregar o Editar Reseña -->
				<% if (userDTO != null && pur != null) { %>
					<div class="card shadow-sm mb-4 bg-light">
						<div class="card-body">
							<h5 class="card-title mb-3">
								<%= rev != null ? "Edita tu reseña" : "Dinos qué te ha parecido la experiencia" %>
							</h5>
							

							
							<!-- Formulario principal con los inputs -->
							<form action="ReviewServlet" method="POST" id="reviewForm">
							
								<input type="hidden" name="from" value="<%= from != null ? from : "" %>">
								
								<input type="hidden" name="operation" value="<%= rev != null ? "update" : "add" %>">
								<input type="hidden" name="presentationId" value="<%= pre.getId() %>">
								
								<div class="mb-3">
	    							<label class="form-label">Puntuación:</label>
	    
	    							<input type="hidden" name="score" id="scoreInput" value="<%= rev != null ? rev.getScore() : "5.0" %>" required>
	
								    <div class="d-flex align-items-center gap-3 flex-wrap">
	        							<!-- Estrellas visuales -->
	        							<div id="starContainer" class="fs-3 text-warning" style="cursor: pointer;">
	            							<i class="bi bi-star-fill star" data-value="1"></i>
	            							<i class="bi bi-star-fill star" data-value="2"></i>
	            							<i class="bi bi-star-fill star" data-value="3"></i>
	            							<i class="bi bi-star-fill star" data-value="4"></i>
	            							<i class="bi bi-star-fill star" data-value="5"></i>
	        							</div>
	
								        <!-- Botones + / - -->
	        							<div class="btn-group" role="group">
	            							<button type="button" class="btn btn-outline-secondary btn-sm" id="btnMinus"><i class="bi bi-dash"></i></button>
	            								<span class="px-3 py-1 border bg-white d-flex align-items-center fw-bold" id="scoreText">
	                								<%= rev != null ? rev.getScore() : "5.0" %>★
									            </span>
	            							<button type="button" class="btn btn-outline-secondary btn-sm" id="btnPlus"><i class="bi bi-plus"></i></button>
	        							</div>
	    							</div>
								</div>
	
								<!-- Llamada al archivo externo de JS -->
								<script src="js/star-rating.js"></script>
	
								<div class="mb-3">
									<label for="content" class="form-label">Comentario:</label>
									<textarea name="content" id="content" class="form-control" rows="2" style="resize: none;"><%= rev != null && rev.getContent() != null ? rev.getContent() : "" %></textarea>
								</div>
							</form>
	
							<!-- Contenedor Flex para colocar los botones lado a lado de forma prolija -->
							<div class="d-flex gap-2">
								<!-- Botón que activa el formulario principal de actualizar/crear mediante el id="reviewForm" -->
								<button type="submit" form="reviewForm" class="btn btn-success">
									<%= rev != null ? "Actualizar Reseña" : "Subir Reseña" %>
								</button>
								
								<!-- Formulario independiente para eliminar (queda al lado) -->
								<% if (rev != null) { %>
									<form action="ReviewServlet" method="POST" class="m-0" onsubmit="return confirm('¿Estás seguro de eliminar tu reseña?');">
										<input type="hidden" name="from" value="<%= from != null ? from : "" %>">
										
										<input type="hidden" name="operation" value="delete">
										<input type="hidden" name="presentationId" value="<%= pre.getId() %>">
										<button type="submit" class="btn btn-danger">
											Eliminar Reseña
										</button>
									</form>
								<% } %>
							</div>
	
						</div>
					</div>
				<% } else if (userDTO == null){ %>
					<div class="alert alert-info text-center">
						<a href="login.jsp">Inicia sesión</a> para dejar tu reseña en esta presentación.
					</div>
				<% } %>
	
				<!-- Mensaje si no hay reseñas -->
				<% if (revs == null || revs.isEmpty()){ %>
					<% if (pur == null){ %>
						<div class="text-center text-muted mb-4">
							<p>Todavía no hay reseñas disponibles</p>
						</div>
					<% } else { %>
						<div class="text-center text-muted mb-4">
							<p>¿Que tal te ha parecido la experiencia? ¡Sé el primero en comentar!</p>
						</div>
					<% }  %>
				<% } else { %>
					<!-- Listado de Reseñas en Tarjetas (Estilo Grid similar a userList) -->
					<div class="row g-4">
						<% for (Review r : revs) { %>
							<div class="col-12 col-md-6 col-lg-4 d-flex align-items-stretch">
								<div class="card w-100 shadow-sm d-flex flex-column justify-content-between">
									<div class="card-body">
										
										<!-- Cabecera de la tarjeta: Usuario y Estrellas -->
										<div class="d-flex justify-content-between align-items-center mb-2">
											<span class="fw-bold text-secondary">
												<i class="bi bi-person-circle"></i> <%= r.getUser().getFullName() %>
											</span>
											<div class="small text-muted">
												    <%= r.getDateTime() != null ? r.getDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : " " %>
											</div>
										</div>
	
										<!-- Renderizado Dinámico de Estrellas con decimales -->
										<div class="mb-3 text-warning fs-5">
											<% double punt = r.getScore();
												for (int i = 1; i <= 5; i++) {
													if (punt >= i) { %>
														<i class="bi bi-star-fill"></i>
											<%      } else if (punt >= i - 0.5) { %>
														<i class="bi bi-star-half"></i>
											<%      } else { %>
														<i class="bi bi-star text-muted"></i>
											<%      } 
												} %>
											<span class="ms-1 fs-6 text-dark fw-bold">(<%= punt %>)</span>
										</div>
	
										<!-- Contenido del comentario -->
										<p class="card-text text-muted"><%= r.getContent() %></p>
									</div>
								</div>
							</div>
						<% } %>
					</div>
				<% } %>
			</div>
		<% } %>
		
		<!-- Modal -->
		<div class="modal fade" id="purchaseModal" tabindex="-1" aria-labelledby="purchaseModalLabel" aria-hidden="true">
			<div class="modal-dialog modal-dialog-centered">
		    	<div class="modal-content">
		    	
		      	<!-- header del modal -->
		      		<div class="modal-header">
		        		<h5 class="modal-title" id="purchaseModalLabel">Comprar Entradas</h5>
		        		<button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
		     		</div>
		
			      	<!-- formulario -->
			      	<form action="PurchaseServlet" method="POST"> 
			        	<div class="modal-body">
			        		<!-- div invisible que prepara los datos para los calculos del js -->
			        		<div id="purchaseData"
							     data-price="<%= pre.getPrice() %>"
							     data-previous-quantity="<%= pur != null ? pur.getQuantity() : 0 %>"
							     data-previous-total="<%= pur != null && pur.getTotalPrice() != null
							         ? pur.getTotalPrice()
							         : java.math.BigDecimal.ZERO %>">
			        		
			        		</div>
							<!-- Mensaje de error -->
							<%if(purchaseErrorMessage != null){%>
								<div class="alert alert-danger" role="alert">
			 						<%= purchaseErrorMessage %>
								</div>
							<%}%>
							
							<input type="hidden" name="from" value="<%= from != null ? from : "" %>">
							
			            	<input type="hidden" name="operation" value="buy">
				            <input type="hidden" name="presentationId" value="<%= pre.getId() %>">
				
				            <p class="mb-2">Vas a comprar entradas para <b><%= pre.getTitle() %></b></p>
				            <p class="text-muted small">Valor de entrada: <b>$<%= pre.getPrice().intValue() %></b></p>
				            
							<!-- Advertencia de las entradas que ya tiene -->
							<%if(pur != null){%>
								<div class="alert alert-warning" role="alert">
			 						<p class = "mb-0">⚠️ Ya tenes <%= pur.getQuantity() %> entradas para esta presentacion.<br>
			 							Tu total a pagar era de $<%= pur.getTotalPrice().intValue() %>
			 						</p>
								</div>
							<%}%>
							
				            <div class="mb-3">
				                <label class="form-label fw-bold">
				                	<%= pur == null ? 
				                	"Cantidad de entradas a comprar:" : "Cantidad de nuevas entradas a comprar:" %>
				                </label>
				                <input type="number" id="quantity" name="quantity" class="form-control" value="1" min="1"  max="<%= pre.getCapacity() %>"  required>
				                       
				                <p class="mt-3">
				                	<%if (pur != null){ %>
				                	<b>Entradas totales:</b> <span id="totalTickets"><%= pur.getQuantity()+1 %></span>
				                	<br>
				                	<%} %>
								    <b>Total a pagar:</b> $<span id="totalPrice"><%= pre.getPrice() %></span>
								</p>
				            </div>
				        </div>
						<!-- Footer modal -->
				        <div class="modal-footer">
				            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
				            <button type="submit" class="btn btn-success">Confirmar Compra</button>
				        </div>
			
			      </form>
		
		    </div>
		  </div>
		</div>
	</div>
    <%@ include file="/WEB-INF/common/scripts.jsp" %>
    
    <!-- calculamos el total de la compra y las entradas totales para mostarlo-->
    <script src="js/calculate-total.js"></script>
	
	<!--Si hay error abro el modal y lo muestro -->
	<% if (request.getAttribute("purchaseErrorMessage") != null) { %>
    <script>
        const purchaseModal = new bootstrap.Modal(document.getElementById("purchaseModal"));
        purchaseModal.show();
    </script>
	<%}%>
</body>

</html>