module GestorCromos {
	requires javafx.controls;
	requires javafx.fxml;
	requires javafx.base;
	requires javafx.graphics;
	
	opens application to javafx.graphics, javafx.fxml;
	opens application.controller to javafx.fxml;
	//opens application.model to javafx.base;
	
	exports application.controller;
	exports application;
	exports application.model;
	exports data;
}