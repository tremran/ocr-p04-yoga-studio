let jwtToken = '';

beforeEach(() => {
  // cy.get('@jwtToken').then ((jwtToken) => {
    cy.intercept("/api/**", (req) => {
        req.url = req.url.replace('4200', '8080');
        req.headers.host = req.headers.host.replace('4200', '8080');
        // req.headers.Authorization = `Bearer: ${jwtToken}`;
        console.log(req.headers);
        // req.continue();
    });
  // })
})

function logUser(email: string, password: string): void {

  cy.visit("/login");

  cy.intercept("/api/auth/**", (req) => {
      req.url = req.url.replace('4200', '8080');
      req.headers.host = req.headers.host.replace('4200', '8080');
      // req.continue();
  }).as("login");
  cy.get('[data-testid="login-form__email"]').type(email);
  cy.get('[data-testid="login-form__password"]').type(password);
  cy.get('[data-testid="login-form__submit"]').click();

  cy.wait("@login");
}

function selectMaterialDropDown(formControlName: string, selectOption: string) {
  cy.get(`[formControlName="${formControlName}"]`).click().then(() => {
    cy.get(`mat-option`).should('contain', selectOption);
    cy.get(`mat-option:contains("${selectOption}")`).first().click().then(() => {
      // After click, mat-select should contain the text of the selected option
      cy.get(`[formcontrolname="${formControlName}"]`).contains(selectOption);
    });
  });
}


describe('Sessions as user spec', () => {
  it('display a list of sessions for user', () => {
    logUser("user1@studio.com", "test!1234");

    cy.location().should((location) => {
      expect(location.pathname).to.eq('/sessions')
    });

    
    
    // on va sur le detail de la première session 
    cy.get('[data-testid="session__item-list"]')
    .get('.item:first-child [data-testid="session-item__detail-button"]')
    .should('be.visible').click();
    
    // on s'inscrit
    // le bouton participate est modifié
    cy.get('[data-testid="session-detail__participate-button"]')
      .should('be.visible').click();

    cy.get('[data-testid="session-detail__cancel-button"]')
      .should('be.visible').click();
    // désinscription de la première session
    // le bouton delete est visible

    //vérification de la page my account
    cy.get('[data-testid="nav__account-link"]')
      .should('be.visible').click();

    cy.get('[data-testid="me__delete-account-button"]').should('be.visible');
    
    // logout
    cy.get('[data-testid="nav__logout-link"]')
      .should('be.visible').click();

    cy.location().should((location) => {
      expect(location.pathname).to.eq('/login')
    });
  });

});
