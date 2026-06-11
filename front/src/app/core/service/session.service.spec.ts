import { TestBed } from '@angular/core/testing';
import {SessionService} from './session.service';
import { SessionInformation } from '../models/sessionInformation.interface';

describe('SessionService', () => {
    let sessionService: SessionService;
    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [
                SessionService
            ]
        });
        sessionService = TestBed.inject(SessionService);
    });

    describe('logIn / logout', () => {
        const sessionInfo: SessionInformation =  {
          token: "string",
          type: "string",
          id: 42,
          username: "string",
          firstName: "string",
          lastName: "string",
          admin: false,
        };

        it('should log in and out the user', () => {
            sessionService.logIn(sessionInfo);
            expect(sessionService.isLogged).toBe(true);
            expect(sessionService.sessionInformation).toMatchObject(sessionInfo);

            sessionService.logOut();
            expect(sessionService.isLogged).toBe(false);
            expect(sessionService.sessionInformation).toBe(undefined);
        });

    });

});