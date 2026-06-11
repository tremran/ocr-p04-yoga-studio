import { TestBed } from '@angular/core/testing';
import { SessionApiService } from './session-api.service';
import { RegisterRequest } from '../models/registerRequest.interface';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting, RequestMatch } from '@angular/common/http/testing';
import { LoginRequest } from '../models/loginRequest.interface';
import { Session } from '../models/session.interface';

describe('SessionApiService', () => {
    let sessionapiService: SessionApiService;
    let httpCtrl: HttpTestingController;
    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [
                SessionApiService,
                provideHttpClient(),
                provideHttpClientTesting()
            ]
        });
        sessionapiService = TestBed.inject(SessionApiService);
        httpCtrl = TestBed.inject(HttpTestingController);
    });

    describe('all', () => {
        const expectedRequest: RequestMatch = { method: "GET", url: "api/session" };
        it('should call the api', () => {
            sessionapiService.all().subscribe();
            httpCtrl.expectOne(expectedRequest);
        });
    });

    describe('detail', () => {
        const sessionId: string = "1";
        const expectedRequest: RequestMatch = { method: "GET", url: "api/session/1" };

        it('should call the api', () => {
            sessionapiService.detail(sessionId).subscribe();
            httpCtrl.expectOne(expectedRequest);
        });
    });

    describe('delete', () => {
        const sessionId: string = "1";
        const expectedRequest: RequestMatch = { method: "DELETE", url: "api/session/1" };

        it('should call the api', () => {
            sessionapiService.delete(sessionId).subscribe();
            httpCtrl.expectOne(expectedRequest);
        });
    });


    describe('create', () => {
      const session: Session = {
        id: 1,
        name: "string",
        description: "string",
        date: new Date(),
        teacher_id: 1,
        users: [1, 2],
        createdAt: new Date(),
        updatedAt: new Date(),
      }

      const expectedRequest: RequestMatch = { method: "POST", url: "api/session" };

      it('should call the api', () => {
          sessionapiService.create(session).subscribe();
          httpCtrl.expectOne(expectedRequest);
      });
    });

    describe('update', () => {
      const session: Session = {
        id: 1,
        name: "string",
        description: "string",
        date: new Date(),
        teacher_id: 1,
        users: [1, 2],
        createdAt: new Date(),
        updatedAt: new Date(),
      }
      const sessionId: string = "1";

      const expectedRequest: RequestMatch = { method: "PUT", url: "api/session/1" };

      it('should call the api', () => {
          sessionapiService.update(sessionId, session).subscribe();
          httpCtrl.expectOne(expectedRequest);
      });
    });

    describe('participate', () => {
      const sessionId: string = "1";
      const userId: string = "2";

      const expectedRequest: RequestMatch = { method: "POST", url: "api/session/1/participate/2" };

      it('should call the api', () => {
          sessionapiService.participate(sessionId, userId).subscribe();
          httpCtrl.expectOne(expectedRequest);
      });
    });

    describe('unparticipate', () => {
      const sessionId: string = "1";
      const userId: string = "2";

      const expectedRequest: RequestMatch = { method: "DELETE", url: "api/session/1/participate/2" };
 
      it('should call the api', () => {
          sessionapiService.unParticipate(sessionId, userId).subscribe();
          httpCtrl.expectOne(expectedRequest);
      });
    });
});