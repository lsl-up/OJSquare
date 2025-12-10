import { OpenAPI } from '../core/OpenAPI';
import { request as __request } from '../core/request';
export class SolutionControllerService {
    /**
     * addSolution
     * @param request request
     * @returns BaseResponse_long_ OK
     * @returns any Created
     * @throws ApiError
     */
    static addSolutionUsingPost(request) {
        return __request(OpenAPI, {
            method: 'POST',
            url: '/api/community/solution/add',
            body: request,
            errors: {
                401: `Unauthorized`,
                403: `Forbidden`,
                404: `Not Found`,
            },
        });
    }
    /**
     * listSolutionByPage
     * @param queryRequest queryRequest
     * @returns BaseResponse_Page_SolutionVO_ OK
     * @returns any Created
     * @throws ApiError
     */
    static listSolutionByPageUsingPost(queryRequest) {
        return __request(OpenAPI, {
            method: 'POST',
            url: '/api/community/solution/list',
            body: queryRequest,
            errors: {
                401: `Unauthorized`,
                403: `Forbidden`,
                404: `Not Found`,
            },
        });
    }
    /**
     * getSolutionById
     * @param id id
     * @returns BaseResponse_SolutionVO_ OK
     * @throws ApiError
     */
    static getSolutionByIdUsingGet(id) {
        return __request(OpenAPI, {
            method: 'GET',
            url: '/api/community/solution/{id}',
            path: {
                'id': id,
            },
            errors: {
                401: `Unauthorized`,
                403: `Forbidden`,
                404: `Not Found`,
            },
        });
    }
}
//# sourceMappingURL=SolutionControllerService.js.map