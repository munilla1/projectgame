
		
		//------------------------------------------------------------------------------
		
	if (window.location.pathname === "/pago-exitoso") {
	
	  const interval = setInterval(async () => {
	    try {
	      const res = await fetch("/api/check-plan");
	      const plan = await res.text();
	
	      if (plan !== "TRIAL") {
	        clearInterval(interval);
	        window.location.href = "/pagPrincipalJuego";
	      }
	
	    } catch (e) {
	      console.error(e);
	    }
	  }, 3000);
	
	}
	
	
	